package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import org.apache.wicket.markup.html.form.*;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import java.util.Map;

public class SignInPage extends AuthBasePage {

    @SpringBean private ApiClient apiClient;

    private String username = "";
    private String password = "";

    public SignInPage() {
        if (PharmacySession.get().isSignedIn()) {
            setResponsePage(DashboardPage.class);
            return;
        }

        add(new FeedbackPanel("feedback"));

        Form<Void> form = new Form<>("signInForm") {
            @Override
            protected void onSubmit() {
                try {
                    Map<String, Object> result = apiClient.signIn(username, password);

                    String cookie = (String) result.getOrDefault("_cookie", "");

                    PharmacySession.get().signIn(
                        (String) result.get("username"),
                        (String) result.get("fullName"),
                        (String) result.get("role"),
                        cookie
                    );
                    setResponsePage(DashboardPage.class);
                } catch (Exception e) {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("401"))
                        error("Invalid username or password.");
                    else
                        error("Sign in failed: " + msg);
                }
            }
        };

        form.add(new TextField<>("username",
            new PropertyModel<>(this, "username")).setRequired(true));
        form.add(new PasswordTextField("password",
            new PropertyModel<>(this, "password")).setRequired(true));
        add(form);
    }
}
