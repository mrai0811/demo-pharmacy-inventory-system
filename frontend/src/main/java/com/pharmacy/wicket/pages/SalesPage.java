package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.dto.*;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.*;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import java.util.*;

public class SalesPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    private String customerName = "";
    private Long   selectedMedicineId;
    private String quantityStr = "1";
    private final List<SaleItemDto> cartItems = new ArrayList<>();

    private WebMarkupContainer cartContainer;
    private Label totalLabel;
    private FeedbackPanel feedback;

    public SalesPage() {
        feedback = new FeedbackPanel("feedback");
        feedback.setOutputMarkupId(true);
        add(feedback);

        String ck = PharmacySession.get().getSessionCookie();
        List<MedicineDto> medicines = apiClient.getAllMedicines(ck);

        Form<Void> form = new Form<>("saleForm");
        form.add(new TextField<>("customerName", new PropertyModel<>(this, "customerName")));

        DropDownChoice<Long> medDrop = new DropDownChoice<>("medicineId",
            new PropertyModel<>(this, "selectedMedicineId"),
            medicines.stream().map(MedicineDto::getId).toList(),
            new IChoiceRenderer<Long>() {
                public Object getDisplayValue(Long id) {
                    return medicines.stream().filter(m -> m.getId().equals(id)).findFirst()
                        .map(m -> m.getName() + " ($" + String.format("%.2f", m.getPrice())
                            + ") — " + m.getStockQuantity() + " left")
                        .orElse("");
                }
                public String getIdValue(Long id, int i) { return String.valueOf(id); }
                public Long getObject(String id, IModel<? extends List<? extends Long>> c) { return Long.parseLong(id); }
            });
        medDrop.setNullValid(true);
        form.add(medDrop);
        form.add(new TextField<>("quantity", new PropertyModel<>(this, "quantityStr")));

        // Add to cart
        form.add(new AjaxButton("addToCart", form) {
            @Override protected void onSubmit(AjaxRequestTarget target) {
                if (selectedMedicineId == null) {
                    error("Please select a medicine."); target.add(feedback); return;
                }
                MedicineDto med = medicines.stream()
                    .filter(m -> m.getId().equals(selectedMedicineId)).findFirst().orElse(null);
                if (med == null) return;
                int qty;
                try { qty = Integer.parseInt(quantityStr == null || quantityStr.isBlank() ? "1" : quantityStr); }
                catch (NumberFormatException e) { error("Quantity must be a number."); target.add(feedback); return; }
                if (qty <= 0) { error("Quantity must be positive."); target.add(feedback); return; }
                if (qty > med.getStockQuantity()) {
                    error("Only " + med.getStockQuantity() + " units available for " + med.getName() + ".");
                    target.add(feedback); return;
                }
                SaleItemDto item = new SaleItemDto();
                item.setMedicine(med);
                item.setQuantity(qty);
                item.setUnitPrice(med.getPrice());
                item.setSubtotal(qty * med.getPrice());
                cartItems.add(item);
                target.add(cartContainer, totalLabel, feedback);
            }
            @Override protected void onError(AjaxRequestTarget target) { target.add(feedback); }
        });

        // Proceed to payment — navigates to PaymentPage carrying the cart
        form.add(new AjaxButton("checkout", form) {
            @Override protected void onSubmit(AjaxRequestTarget target) {
                if (cartItems.isEmpty()) {
                    error("Cart is empty. Add medicines before proceeding.");
                    target.add(feedback); return;
                }
                // Store cart in session, navigate via PageParameters
                PaymentRequest req = new PaymentRequest(
                    customerName == null || customerName.isBlank() ? "Walk-in" : customerName,
                    new ArrayList<>(cartItems)
                );
                getSession().setAttribute("pendingPayment", req);
                setResponsePage(PaymentPage.class, new org.apache.wicket.request.mapper.parameter.PageParameters());
            }
            @Override protected void onError(AjaxRequestTarget target) { target.add(feedback); }
        });

        // Cart container wrapping ListView
        cartContainer = new WebMarkupContainer("cartContainer");
        cartContainer.setOutputMarkupId(true);
        cartContainer.add(new ListView<SaleItemDto>("cartItems", cartItems) {
            @Override protected void populateItem(ListItem<SaleItemDto> item) {
                SaleItemDto si = item.getModelObject();
                item.add(new Label("ciName",     si.getMedicine().getName()));
                item.add(new Label("ciQty",      si.getQuantity()));
                item.add(new Label("ciPrice",    String.format("$%.2f", si.getUnitPrice())));
                item.add(new Label("ciSubtotal", String.format("$%.2f", si.getSubtotal())));
                item.add(new AjaxLink<Void>("ciRemove") {
                    @Override public void onClick(AjaxRequestTarget target) {
                        cartItems.remove(si);
                        target.add(cartContainer, totalLabel);
                    }
                });
            }
        });
        form.add(cartContainer);

        totalLabel = new Label("cartTotal", (IModel<String>) () -> {
            double total = cartItems.stream().mapToDouble(SaleItemDto::getSubtotal).sum();
            return String.format("$%.2f", total);
        });
        totalLabel.setOutputMarkupId(true);
        form.add(totalLabel);
        add(form);

        // Recent sales
        WebMarkupContainer recentContainer = new WebMarkupContainer("recentContainer");
        recentContainer.setOutputMarkupId(true);
        recentContainer.add(new ListView<SaleDto>("recentSales", apiClient.getRecentSales(ck)) {
            @Override protected void populateItem(ListItem<SaleDto> item) {
                SaleDto s = item.getModelObject();
                item.add(new Label("sId",       "#" + s.getId()));
                item.add(new Label("sCustomer", s.getCustomerName() != null ? s.getCustomerName() : "Walk-in"));
                item.add(new Label("sDate",     s.getSaleDate() != null
                    ? s.getSaleDate().toString().replace("T"," ").substring(0,16) : "—"));
                item.add(new Label("sItems",    s.getItems() != null ? s.getItems().size()+" items" : "0 items"));
                item.add(new Label("sTotal",    String.format("$%.2f", s.getTotalAmount())));
            }
        });
        add(recentContainer);
    }
}
