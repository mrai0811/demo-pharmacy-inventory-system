package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.dto.*;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.*;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import java.util.*;

public class MedicineFormPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    private String name="", genericName="", manufacturer="";
    private String price="", stock="", expiryDate="";
    private Long   categoryId, supplierId;

    public MedicineFormPage() {
        String ck = PharmacySession.get().getSessionCookie();

        add(new Label("pageTitle", "Add new medicine"));
        add(new FeedbackPanel("feedback"));
        add(new BookmarkablePageLink<>("backLink", MedicineListPage.class));

        List<CategoryDto> categories = apiClient.getAllCategories(ck);
        List<SupplierDto> suppliers  = apiClient.getAllSuppliers(ck);

        Form<Void> form = new Form<>("form") {
            @Override protected void onSubmit() {
                try {
                    Map<String,Object> body = new LinkedHashMap<>();
                    body.put("name", name.trim());
                    body.put("genericName",   genericName.trim());
                    body.put("manufacturer",  manufacturer.trim());
                    body.put("price",         price.trim());
                    body.put("stockQuantity", stock.trim());
                    body.put("expiryDate",    expiryDate.trim());
                    if (categoryId != null) body.put("categoryId", categoryId);
                    if (supplierId != null) body.put("supplierId", supplierId);
                    apiClient.saveMedicine(body, ck);
                    setResponsePage(MedicineListPage.class);
                } catch (Exception e) { error("Failed: " + e.getMessage()); }
            }
        };

        form.add(new TextField<>("name",        new PropertyModel<>(this,"name")).setRequired(true));
        form.add(new TextField<>("genericName", new PropertyModel<>(this,"genericName")));
        form.add(new TextField<>("manufacturer",new PropertyModel<>(this,"manufacturer")));
        form.add(new TextField<>("price",       new PropertyModel<>(this,"price")).setRequired(true));
        form.add(new TextField<>("stock",       new PropertyModel<>(this,"stock")).setRequired(true));
        form.add(new TextField<>("expiryDate",  new PropertyModel<>(this,"expiryDate")).setRequired(true));
        form.add(buildCatDrop(categories));
        form.add(buildSupDrop(suppliers));
        add(form);
    }

    private DropDownChoice<Long> buildCatDrop(List<CategoryDto> cats) {
        return new DropDownChoice<>("categoryId", new PropertyModel<>(this,"categoryId"),
            cats.stream().map(CategoryDto::getId).toList(),
            new IChoiceRenderer<Long>() {
                public Object getDisplayValue(Long id) { return cats.stream().filter(c->c.getId().equals(id)).findFirst().map(CategoryDto::getName).orElse(""); }
                public String getIdValue(Long id, int i) { return String.valueOf(id); }
                public Long getObject(String id, org.apache.wicket.model.IModel<? extends List<? extends Long>> c) { return Long.parseLong(id); }
            });
    }

    private DropDownChoice<Long> buildSupDrop(List<SupplierDto> sups) {
        return new DropDownChoice<>("supplierId", new PropertyModel<>(this,"supplierId"),
            sups.stream().map(SupplierDto::getId).toList(),
            new IChoiceRenderer<Long>() {
                public Object getDisplayValue(Long id) { return sups.stream().filter(s->s.getId().equals(id)).findFirst().map(SupplierDto::getName).orElse(""); }
                public String getIdValue(Long id, int i) { return String.valueOf(id); }
                public Long getObject(String id, org.apache.wicket.model.IModel<? extends List<? extends Long>> c) { return Long.parseLong(id); }
            });
    }
}
