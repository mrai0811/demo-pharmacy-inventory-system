package com.pharmacy.wicket.panels;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.pages.*;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.spring.injection.annot.SpringBean;

public class NavigationPanel extends Panel {

    @SpringBean private ApiClient apiClient;

    public NavigationPanel(String id) {
        super(id);

        PharmacySession session = PharmacySession.get();
        boolean isAdmin = session.isAdmin();

        add(new Label("navFullName", session.getFullName() != null ? session.getFullName() : ""));
        add(new Label("navRole",     isAdmin ? "Admin" : "Pharmacist"));

        add(new BookmarkablePageLink<>("linkDashboard", DashboardPage.class));
        add(new BookmarkablePageLink<>("linkMedicines", MedicineListPage.class));
        add(new BookmarkablePageLink<>("linkSales",     SalesPage.class));

        WebMarkupContainer adminLinks = new WebMarkupContainer("adminLinks");
        adminLinks.setVisible(isAdmin);
        adminLinks.add(new BookmarkablePageLink<>("linkSuppliers",  SuppliersPage.class));
        adminLinks.add(new BookmarkablePageLink<>("linkCategories", CategoriesPage.class));
        adminLinks.add(new BookmarkablePageLink<>("linkUsers",      UsersPage.class));
        add(adminLinks);

        // Use regular Link (not AjaxLink) so sign out does a full redirect
        // AjaxLink invalidates the session then tries to Ajax-update the same
        // page — which fails because the session is gone
        add(new Link<Void>("signOutLink") {
            @Override
            public void onClick() {
                String cookie = PharmacySession.get().getSessionCookie();
                // Tell backend to invalidate its session
                try { apiClient.signOut(cookie); } catch (Exception ignored) {}
                // Invalidate Wicket session
                PharmacySession.get().signOut();
                // Full redirect to sign-in
                setResponsePage(SignInPage.class);
            }
        });
    }
}