package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.dto.MedicineDto;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import java.util.List;

public class MedicineListPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    private final Model<String> searchModel = Model.of("");
    private WebMarkupContainer  tableContainer;
    private FeedbackPanel       feedback;

    public MedicineListPage() {
        String ck = PharmacySession.get().getSessionCookie();

        feedback = new FeedbackPanel("feedback");
        feedback.setOutputMarkupId(true);
        add(feedback);

        add(new BookmarkablePageLink<>("addMedicineLink", MedicineFormPage.class));

        TextField<String> searchField = new TextField<>("searchField", searchModel);
        searchField.setOutputMarkupId(true);
        searchField.add(new AjaxFormComponentUpdatingBehavior("input") {
            @Override protected void onUpdate(AjaxRequestTarget target) {
                target.add(tableContainer);
            }
        });
        add(searchField);

        tableContainer = new WebMarkupContainer("tableContainer");
        tableContainer.setOutputMarkupId(true);

        tableContainer.add(new ListView<MedicineDto>("medicineTable", () -> {
            String q = searchModel.getObject();
            if (q != null && !q.trim().isEmpty())
                return apiClient.searchMedicines(q.trim(), ck);
            return apiClient.getAllMedicines(ck);
        }) {
            @Override protected void populateItem(ListItem<MedicineDto> item) {
                MedicineDto m = item.getModelObject();
                item.add(new Label("medName",         m.getName()));
                item.add(new Label("medGeneric",      m.getGenericName()  != null ? m.getGenericName()  : "—"));
                item.add(new Label("medManufacturer", m.getManufacturer() != null ? m.getManufacturer() : "—"));
                item.add(new Label("medCategory",     m.getCategoryName())
                    .add(AttributeModifier.replace("class","badge badge-category")));
                item.add(new Label("medSupplier",     m.getSupplierName()));
                item.add(new Label("medPrice",        String.format("$%.2f", m.getPrice())));
                item.add(new Label("medStock",        m.getStockQuantity()+" units")
                    .add(AttributeModifier.replace("class","badge "+m.getStockBadge())));
                item.add(new Label("medExpiry", m.getExpiryDate()!=null?m.getExpiryDate().toString():"—")
                    .add(AttributeModifier.replace("class",
                        m.isExpired()?"text-danger":m.isExpiringSoon()?"text-warning":"")));

                PageParameters params = new PageParameters();
                params.add("id", m.getId());
                item.add(new BookmarkablePageLink<>("editLink", MedicineEditPage.class, params));

                item.add(new AjaxLink<Void>("deleteLink") {
                    @Override public void onClick(AjaxRequestTarget target) {
                        try {
                            apiClient.deleteMedicine(m.getId(), ck);
                            success("'" + m.getName() + "' deleted.");
                        } catch (Exception e) { error("Delete failed: " + e.getMessage()); }
                        target.add(tableContainer, feedback);
                    }
                });
            }
        });
        add(tableContainer);
    }
}
