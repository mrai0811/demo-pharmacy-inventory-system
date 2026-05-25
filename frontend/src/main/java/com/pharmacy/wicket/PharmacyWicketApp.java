package com.pharmacy.wicket;

import com.pharmacy.wicket.pages.*;
import org.apache.wicket.Page;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.Session;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.request.Request;
import org.apache.wicket.request.Response;
import org.apache.wicket.settings.RequestCycleSettings;
import org.apache.wicket.spring.injection.annot.SpringComponentInjector;
import org.springframework.stereotype.Component;

@Component("pharmacyWicketApp")
public class PharmacyWicketApp extends WebApplication {

    @Override
    public Class<? extends Page> getHomePage() {
        return SignInPage.class;
    }

    @Override
    public void init() {
        super.init();
        getComponentInstantiationListeners().add(new SpringComponentInjector(this));
        getRequestCycleSettings().setRenderStrategy(
                RequestCycleSettings.RenderStrategy.ONE_PASS_RENDER);

        // Root URL → SignInPage
        mountPage("/",             SignInPage.class);

        // Auth pages — no session required
        mountPage("/signin",       SignInPage.class);
        mountPage("/signup",       SignUpPage.class);

        // App pages — BasePage guards these with session check
        mountPage("/dashboard",            DashboardPage.class);
        mountPage("/medicines",            MedicineListPage.class);
        mountPage("/medicines/add",        MedicineFormPage.class);
        mountPage("/medicines/edit/${id}", MedicineEditPage.class);
        mountPage("/sales",                SalesPage.class);
        mountPage("/payment",              PaymentPage.class);
        mountPage("/suppliers",            SuppliersPage.class);
        mountPage("/categories",           CategoriesPage.class);
        mountPage("/users",                UsersPage.class);
    }

    @Override
    public Session newSession(Request request, Response response) {
        return new PharmacySession(request);
    }
}