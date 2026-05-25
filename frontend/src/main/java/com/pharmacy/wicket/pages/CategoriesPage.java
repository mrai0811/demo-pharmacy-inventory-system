package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.dto.CategoryDto;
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

public class CategoriesPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    // Store as field so loadCategories() can access it
    private final String ck = PharmacySession.get().getSessionCookie();

    private String catName = "", catDescription = "";
    private WebMarkupContainer tableContainer;
    private FeedbackPanel feedback;

    public CategoriesPage() {
        feedback = new FeedbackPanel("feedback");
        feedback.setOutputMarkupId(true);
        add(feedback);

        tableContainer = new WebMarkupContainer("tableContainer");
        tableContainer.setOutputMarkupId(true);

        tableContainer.add(new ListView<CategoryDto>("categoryList", this::loadCategories) {
            @Override
            protected void populateItem(ListItem<CategoryDto> item) {
                CategoryDto c = item.getModelObject();
                item.add(new Label("cName",        c.getName()));
                item.add(new Label("cDescription", c.getDescription() != null ? c.getDescription() : "—"));
                item.add(new AjaxLink<Void>("cDelete") {
                    @Override
                    public void onClick(AjaxRequestTarget target) {
                        try {
                            apiClient.deleteCategory(c.getId(), ck);
                            success("Category \"" + c.getName() + "\" deleted.");
                        } catch (Exception e) {
                            error("Cannot delete: " + e.getMessage());
                        }
                        target.add(tableContainer, feedback);
                    }
                });
            }
        });
        add(tableContainer);

        Form<Void> form = new Form<>("categoryForm");

        TextField<String> nameField = new TextField<>("catName", new PropertyModel<>(this, "catName"));
        nameField.setRequired(true);
        form.add(nameField);
        form.add(new TextField<>("catDescription", new PropertyModel<>(this, "catDescription")));

        form.add(new AjaxButton("saveCategory", form) {
            @Override
            protected void onSubmit(AjaxRequestTarget target) {
                try {
                    Map<String, String> body = new LinkedHashMap<>();
                    body.put("name",        catName.trim());
                    body.put("description", catDescription != null ? catDescription.trim() : "");
                    apiClient.saveCategory(body, ck);
                    catName = ""; catDescription = "";
                    success("Category added successfully.");
                    target.add(tableContainer, feedback);
                } catch (Exception e) {
                    error("Failed: " + e.getMessage());
                    target.add(feedback);
                }
            }
            @Override
            protected void onError(AjaxRequestTarget target) {
                error("Category name is required.");
                target.add(feedback);
            }
        });
        add(form);
    }

    private List<CategoryDto> loadCategories() {
        return apiClient.getAllCategories(ck);
    }
}