package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.dto.SupplierDto;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SuppliersPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    // Store as field so loadSuppliers() can access it
    private final String ck = PharmacySession.get().getSessionCookie();

    private String supName = "", supEmail = "", supPhone = "", supAddress = "";
    private WebMarkupContainer tableContainer;
    private FeedbackPanel feedback;

    public SuppliersPage() {
        feedback = new FeedbackPanel("feedback");
        feedback.setOutputMarkupId(true);
        add(feedback);

        tableContainer = new WebMarkupContainer("tableContainer");
        tableContainer.setOutputMarkupId(true);

        tableContainer.add(new ListView<SupplierDto>("supplierList", this::loadSuppliers) {
            @Override
            protected void populateItem(ListItem<SupplierDto> item) {
                SupplierDto s = item.getModelObject();
                item.add(new Label("sName",    s.getName()));
                item.add(new Label("sEmail",   s.getContactEmail() != null ? s.getContactEmail() : "—"));
                item.add(new Label("sPhone",   s.getPhone()        != null ? s.getPhone()        : "—"));
                item.add(new Label("sAddress", s.getAddress()      != null ? s.getAddress()      : "—"));
                item.add(new AjaxLink<Void>("sDelete") {
                    @Override
                    public void onClick(AjaxRequestTarget target) {
                        try {
                            apiClient.deleteSupplier(s.getId(), ck);
                            success("Supplier \"" + s.getName() + "\" deleted.");
                        } catch (Exception e) {
                            error("Cannot delete: " + e.getMessage());
                        }
                        target.add(tableContainer, feedback);
                    }
                });
            }
        });
        add(tableContainer);

        Form<Void> form = new Form<>("supplierForm");

        TextField<String> nameField = new TextField<>("supName", new PropertyModel<>(this, "supName"));
        nameField.setRequired(true);
        form.add(nameField);
        form.add(new TextField<>("supEmail",   new PropertyModel<>(this, "supEmail")));
        form.add(new TextField<>("supPhone",   new PropertyModel<>(this, "supPhone")));
        form.add(new TextField<>("supAddress", new PropertyModel<>(this, "supAddress")));

        form.add(new AjaxButton("saveSupplier", form) {
            @Override
            protected void onSubmit(AjaxRequestTarget target) {
                try {
                    Map<String, String> body = new LinkedHashMap<>();
                    body.put("name",         supName.trim());
                    body.put("contactEmail", supEmail   != null ? supEmail.trim()   : "");
                    body.put("phone",        supPhone   != null ? supPhone.trim()   : "");
                    body.put("address",      supAddress != null ? supAddress.trim() : "");
                    apiClient.saveSupplier(body, ck);
                    supName = ""; supEmail = ""; supPhone = ""; supAddress = "";
                    success("Supplier added successfully.");
                    target.add(tableContainer, feedback);
                } catch (Exception e) {
                    error("Failed: " + e.getMessage());
                    target.add(feedback);
                }
            }
            @Override
            protected void onError(AjaxRequestTarget target) {
                error("Supplier name is required.");
                target.add(feedback);
            }
        });
        add(form);
    }

    private List<SupplierDto> loadSuppliers() {
        return apiClient.getAllSuppliers(ck);
    }
}