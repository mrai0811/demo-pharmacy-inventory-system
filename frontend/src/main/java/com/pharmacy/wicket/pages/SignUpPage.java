package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import org.apache.wicket.markup.html.form.*;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import java.util.*;

public class SignUpPage extends AuthBasePage {

    @SpringBean private ApiClient apiClient;

    private String username = "";
    private String password = "";
    private String confirmPassword = "";
    private String fullName = "";
    private String email = "";
    private String role = "PHARMACIST";

    public SignUpPage() {
        if (PharmacySession.get().isSignedIn()) {
            setResponsePage(DashboardPage.class);
            return;
        }

        add(new FeedbackPanel("feedback"));

        Form<Void> form = new Form<>("signUpForm") {
            @Override
            protected void onSubmit() {
                if (!password.equals(confirmPassword)) {
                    error("Passwords do not match."); return;
                }
                if (password.length() < 6) {
                    error("Password must be at least 6 characters."); return;
                }
                try {
                    Map<String, Object> result = apiClient.signUp(
                        username, password, fullName, email, role);
                    success("Account created! Please sign in.");
                    setResponsePage(SignInPage.class);
                } catch (Exception e) {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("400:"))
                        error(msg.substring(msg.indexOf("error") + 8).replace("\"}", "").replace("\"",""));
                    else
                        error("Sign up failed: " + msg);
                }
            }
        };

        form.add(new TextField<>("fullName", new PropertyModel<>(this, "fullName")).setRequired(true));
        form.add(new TextField<>("username", new PropertyModel<>(this, "username")).setRequired(true));
        form.add(new TextField<>("email",    new PropertyModel<>(this, "email")));
        form.add(new PasswordTextField("password",
            new PropertyModel<>(this, "password")).setRequired(true));
        form.add(new PasswordTextField("confirmPassword",
            new PropertyModel<>(this, "confirmPassword")).setRequired(true));

        // Role dropdown — only shown if NOT first user (first user is always ADMIN)
        DropDownChoice<String> roleDrop = new DropDownChoice<>("role",
            new PropertyModel<>(this, "role"),
            List.of("PHARMACIST", "ADMIN"),
            new IChoiceRenderer<String>() {
                public Object getDisplayValue(String s) {
                    return "ADMIN".equals(s) ? "Admin" : "Pharmacist";
                }
                public String getIdValue(String s, int i) { return s; }
                public String getObject(String id,
                    org.apache.wicket.model.IModel<? extends List<? extends String>> c) { return id; }
            });
        form.add(roleDrop);
        add(form);
    }
}
