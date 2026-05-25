package com.pharmacy.wicket.pages;

import org.apache.wicket.markup.head.CssUrlReferenceHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.html.WebPage;

public abstract class AuthBasePage extends WebPage {
    @Override
    public void renderHead(IHeaderResponse r) {
        super.renderHead(r);
        r.render(CssUrlReferenceHeaderItem.forUrl("/css/pharmacy.css"));
    }
}
