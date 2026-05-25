package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import java.util.*;

public class UsersPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    public UsersPage() {
        // Only ADMIN can access
        if (!PharmacySession.get().isAdmin()) {
            setResponsePage(DashboardPage.class);
            return;
        }

        FeedbackPanel feedback = new FeedbackPanel("feedback");
        feedback.setOutputMarkupId(true);
        add(feedback);

        WebMarkupContainer tableContainer = new WebMarkupContainer("tableContainer");
        tableContainer.setOutputMarkupId(true);

        tableContainer.add(new ListView<Map<String, Object>>("userList", this::loadUsers) {
            @Override
            protected void populateItem(ListItem<Map<String, Object>> item) {
                Map<String, Object> u = item.getModelObject();
                item.add(new Label("uFullName", str(u, "fullName")));
                item.add(new Label("uUsername", str(u, "username")));
                item.add(new Label("uEmail",    str(u, "email")));
                item.add(new Label("uRole",     str(u, "role")));
                item.add(new Label("uActive",   Boolean.TRUE.equals(u.get("active")) ? "Active" : "Inactive"));
                item.add(new Label("uCreated",  str(u, "createdAt").replace("T"," ").substring(0, Math.min(16, str(u,"createdAt").length()))));
            }
        });
        add(tableContainer);
    }

    private List<Map<String, Object>> loadUsers() {
        return apiClient.getAllUsers(PharmacySession.get().getSessionCookie());
    }

    private String str(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v != null ? v.toString() : "—";
    }
}
