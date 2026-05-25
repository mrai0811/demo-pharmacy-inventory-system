package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.dto.*;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.*;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import java.util.*;

public class PaymentPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    // Payment fields
    private String paymentMethod  = "CASH";
    private String amountTendered = "";
    private String cardNumber     = "";
    private String cardHolder     = "";
    private String cardExpiry     = "";
    private String cardCvv        = "";

    private Long savedSaleId = null;

    // UI components
    private WebMarkupContainer cashSection;
    private WebMarkupContainer cardSection;
    private WebMarkupContainer changeRow;
    private WebMarkupContainer formPanel;
    private WebMarkupContainer successPanel;
    private WebMarkupContainer summaryContainer;
    private Label              changeLabel;
    private Label              successSaleId;
    private Label              successChange;
    private FeedbackPanel      feedback;

    // Single PageParameters constructor — Wicket requirement
    public PaymentPage(PageParameters params) {
        super();

        PaymentRequest paymentRequest =
            (PaymentRequest) getSession().getAttribute("pendingPayment");

        // Guard: if no cart in session go back to sales
        if (paymentRequest == null || paymentRequest.getCartItems() == null
                || paymentRequest.getCartItems().isEmpty()) {
            setResponsePage(SalesPage.class);
            return;
        }

        buildPage(paymentRequest);
    }

    private void buildPage(PaymentRequest pr) {
        feedback = new FeedbackPanel("feedback");
        feedback.setOutputMarkupId(true);
        add(feedback);

        // Back link
        add(new BookmarkablePageLink<>("backToSales", SalesPage.class));

        // ── Order summary ──────────────────────────────────────────
        add(new Label("summaryCustomer",
            pr.getCustomerName() != null ? pr.getCustomerName() : "Walk-in"));
        add(new Label("summaryTotal",
            String.format("$%.2f", pr.getTotal())));
        add(new Label("summaryItemCount",
            pr.getCartItems().size() + " item(s)"));

        summaryContainer = new WebMarkupContainer("summaryContainer");
        summaryContainer.setOutputMarkupId(true);
        summaryContainer.add(new ListView<SaleItemDto>("summaryItems", pr.getCartItems()) {
            @Override protected void populateItem(ListItem<SaleItemDto> item) {
                SaleItemDto si = item.getModelObject();
                item.add(new Label("siName",     si.getMedicine().getName()));
                item.add(new Label("siQty",      "x" + si.getQuantity()));
                item.add(new Label("siSubtotal", String.format("$%.2f", si.getSubtotal())));
            }
        });
        add(summaryContainer);

        // ── Success panel (hidden until payment confirmed) ─────────
        successPanel = new WebMarkupContainer("successPanel");
        successPanel.setOutputMarkupId(true);
        successPanel.setVisible(false);

        successSaleId = new Label("successSaleId",
            (IModel<String>) () -> savedSaleId != null ? "#" + savedSaleId : "—");
        successSaleId.setOutputMarkupId(true);
        successPanel.add(successSaleId);
        successPanel.add(new Label("successTotal",
            String.format("$%.2f", pr.getTotal())));
        successPanel.add(new Label("successCustomer",
            pr.getCustomerName() != null ? pr.getCustomerName() : "Walk-in"));
        successChange = new Label("successChange",
            (IModel<String>) () -> {
                if ("CASH".equals(paymentMethod) && !amountTendered.isBlank()) {
                    try {
                        double change = Double.parseDouble(amountTendered) - pr.getTotal();
                        return change >= 0 ? String.format("$%.2f", change) : "$0.00";
                    } catch (Exception ignored) {}
                }
                return "N/A";
            });
        successChange.setOutputMarkupId(true);
        successPanel.add(successChange);
        successPanel.add(new BookmarkablePageLink<>("newSaleLink", SalesPage.class));
        add(successPanel);

        // ── Payment form panel ─────────────────────────────────────
        formPanel = new WebMarkupContainer("formPanel");
        formPanel.setOutputMarkupId(true);

        Form<Void> form = new Form<>("paymentForm");

        // Payment method radio
        RadioChoice<String> methodChoice = new RadioChoice<>("paymentMethod",
            new PropertyModel<>(this, "paymentMethod"),
            List.of("CASH", "CARD", "INSURANCE"),
            new IChoiceRenderer<String>() {
                public Object getDisplayValue(String s) {
                    return switch (s) {
                        case "CASH"      -> "Cash";
                        case "CARD"      -> "Card / Debit";
                        case "INSURANCE" -> "Insurance";
                        default -> s;
                    };
                }
                public String getIdValue(String s, int i) { return s; }
                public String getObject(String id,
                    org.apache.wicket.model.IModel<? extends List<? extends String>> c) { return id; }
            });
        methodChoice.setSuffix("&nbsp;&nbsp;");
        methodChoice.add(new org.apache.wicket.ajax.form.AjaxFormChoiceComponentUpdatingBehavior() {
            @Override protected void onUpdate(AjaxRequestTarget target) {
                cashSection.setVisible("CASH".equals(paymentMethod));
                cardSection.setVisible("CARD".equals(paymentMethod));
                target.add(cashSection, cardSection);
            }
        });
        form.add(methodChoice);

        // Cash section
        cashSection = new WebMarkupContainer("cashSection");
        cashSection.setOutputMarkupId(true);
        cashSection.setVisible(true);

        TextField<String> tenderedField = new TextField<>("amountTendered",
            new PropertyModel<>(this, "amountTendered"));
        tenderedField.add(new org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior("input") {
            @Override protected void onUpdate(AjaxRequestTarget target) {
                target.add(changeRow);
            }
        });
        cashSection.add(tenderedField);

        changeRow = new WebMarkupContainer("changeRow");
        changeRow.setOutputMarkupId(true);
        changeLabel = new Label("changeAmount", (IModel<String>) () -> {
            try {
                double tendered = Double.parseDouble(amountTendered);
                double change   = tendered - pr.getTotal();
                return change >= 0
                    ? String.format("$%.2f change", change)
                    : String.format("$%.2f short", Math.abs(change));
            } catch (Exception e) { return "—"; }
        });
        changeLabel.setOutputMarkupId(true);
        changeRow.add(changeLabel);
        cashSection.add(changeRow);
        form.add(cashSection);

        // Card section
        cardSection = new WebMarkupContainer("cardSection");
        cardSection.setOutputMarkupId(true);
        cardSection.setVisible(false);
        cardSection.add(new TextField<>("cardNumber", new PropertyModel<>(this, "cardNumber")));
        cardSection.add(new TextField<>("cardHolder", new PropertyModel<>(this, "cardHolder")));
        cardSection.add(new TextField<>("cardExpiry", new PropertyModel<>(this, "cardExpiry")));
        cardSection.add(new TextField<>("cardCvv",    new PropertyModel<>(this, "cardCvv")));
        form.add(cardSection);

        // Confirm payment
        form.add(new AjaxButton("confirmPayment", form) {
            @Override
            protected void onSubmit(AjaxRequestTarget target) {
                // Validate
                if ("CASH".equals(paymentMethod)) {
                    if (amountTendered.isBlank()) {
                        error("Please enter amount tendered.");
                        target.add(feedback); return;
                    }
                    try {
                        double tendered = Double.parseDouble(amountTendered);
                        if (tendered < pr.getTotal()) {
                            error(String.format("Amount tendered ($%.2f) is less than total ($%.2f).",
                                tendered, pr.getTotal()));
                            target.add(feedback); return;
                        }
                    } catch (NumberFormatException e) {
                        error("Amount tendered must be a valid number.");
                        target.add(feedback); return;
                    }
                } else if ("CARD".equals(paymentMethod)) {
                    if (cardNumber.isBlank() || cardHolder.isBlank()
                            || cardExpiry.isBlank() || cardCvv.isBlank()) {
                        error("Please fill in all card details.");
                        target.add(feedback); return;
                    }
                    if (cardNumber.replaceAll("[\\s-]", "").length() < 16) {
                        error("Card number must be 16 digits.");
                        target.add(feedback); return;
                    }
                }

                // Build sale payload
                try {
                    Map<String, Object> saleBody = new LinkedHashMap<>();
                    saleBody.put("customerName", pr.getCustomerName() != null
                        ? pr.getCustomerName() : "Walk-in");

                    List<Map<String, Object>> items = new ArrayList<>();
                    for (SaleItemDto ci : pr.getCartItems()) {
                        Map<String, Object> im = new LinkedHashMap<>();
                        im.put("medicineId", ci.getMedicine().getId());
                        im.put("quantity",   ci.getQuantity());
                        items.add(im);
                    }
                    saleBody.put("items", items);

                    String ck = PharmacySession.get().getSessionCookie();
                    SaleDto saved = apiClient.processSale(saleBody, ck);
                    savedSaleId = saved != null ? saved.getId() : null;

                    // Clear session cart
                    getSession().setAttribute("pendingPayment", null);

                    // Swap panels
                    formPanel.setVisible(false);
                    successPanel.setVisible(true);
                    target.add(formPanel, successPanel, feedback);

                } catch (Exception e) {
                    error("Payment failed: " + e.getMessage());
                    target.add(feedback);
                }
            }

            @Override
            protected void onError(AjaxRequestTarget target) {
                target.add(feedback);
            }
        });

        formPanel.add(form);
        add(formPanel);
    }
}
