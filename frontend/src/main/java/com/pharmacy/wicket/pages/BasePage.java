package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.panels.NavigationPanel;
import org.apache.wicket.markup.head.CssUrlReferenceHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.html.WebPage;

public abstract class BasePage extends WebPage {

    public BasePage() {
        if (!PharmacySession.get().isSignedIn()) {
            setResponsePage(SignInPage.class);
            return;
        }
        add(new NavigationPanel("navigation"));
    }

    @Override
    public void renderHead(IHeaderResponse r) {
        super.renderHead(r);
        r.render(CssUrlReferenceHeaderItem.forUrl("/css/pharmacy.css"));
    }
}
