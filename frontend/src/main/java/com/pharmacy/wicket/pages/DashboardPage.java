package com.pharmacy.wicket.pages;

import com.pharmacy.wicket.PharmacySession;
import com.pharmacy.wicket.client.ApiClient;
import com.pharmacy.wicket.dto.*;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.*;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.AttributeModifier;
import java.util.*;

public class DashboardPage extends BasePage {

    @SpringBean private ApiClient apiClient;

    public DashboardPage() {
        String  ck      = PharmacySession.get().getSessionCookie();
        boolean isAdmin = PharmacySession.get().isAdmin();

        // ── Stats (available to all roles) ────────────────────────
        StatsDto           stats     = apiClient.getMedicineStats(ck);
        Map<String,Object> saleStats = apiClient.getSaleStats(ck);

        long   total    = stats     != null ? stats.getTotal()        : 0;
        long   lowStock = stats     != null ? stats.getLowStock()     : 0;
        long   expiring = stats     != null ? stats.getExpiringSoon() : 0;
        double revenue  = saleStats != null ? ((Number) saleStats.getOrDefault("todayRevenue", 0)).doubleValue() : 0;
        long   txCount  = saleStats != null ? ((Number) saleStats.getOrDefault("todayCount",   0)).longValue()   : 0;

        add(new Label("totalMedicines", total));
        add(new Label("lowStockCount",  lowStock));
        add(new Label("expiringSoon",   expiring));
        add(new Label("todayRevenue",   String.format("$%.2f", revenue)));
        add(new Label("todayTxCount",   txCount + " transactions"));

        // ── Low stock list (all roles) ─────────────────────────────
        add(new ListView<MedicineDto>("lowStockList", apiClient.getLowStock(ck)) {
            @Override protected void populateItem(ListItem<MedicineDto> item) {
                MedicineDto m = item.getModelObject();
                item.add(new Label("lsName",    m.getName()));
                item.add(new Label("lsGeneric", m.getGenericName() != null ? m.getGenericName() : "—"));
                item.add(new Label("lsStock",   m.getStockQuantity() + " units")
                        .add(AttributeModifier.replace("class", "badge " + m.getStockBadge())));
                item.add(new Label("lsSupplier",m.getSupplierName()));
            }
        });

        // ── Expiring soon (all roles) ──────────────────────────────
        add(new ListView<MedicineDto>("expiringList", apiClient.getExpiringSoon(ck)) {
            @Override protected void populateItem(ListItem<MedicineDto> item) {
                MedicineDto m = item.getModelObject();
                item.add(new Label("exName",  m.getName()));
                item.add(new Label("exDate",  m.getExpiryDate() != null ? m.getExpiryDate().toString() : "—")
                        .add(AttributeModifier.replace("class", m.isExpired() ? "text-danger" : "text-warning")));
                item.add(new Label("exStock", m.getStockQuantity() + " units"));
            }
        });

        // ── Recent sales (all roles) ───────────────────────────────
        add(new ListView<SaleDto>("recentSalesList", apiClient.getRecentSales(ck)) {
            @Override protected void populateItem(ListItem<SaleDto> item) {
                SaleDto s = item.getModelObject();
                item.add(new Label("rsSaleId",    "#" + s.getId()));
                item.add(new Label("rsCustomer",  s.getCustomerName() != null ? s.getCustomerName() : "Walk-in"));
                item.add(new Label("rsDate",      s.getSaleDate() != null
                        ? s.getSaleDate().toString().replace("T"," ").substring(0,16) : "—"));
                item.add(new Label("rsItemCount", s.getItems() != null ? s.getItems().size()+" items" : "0 items"));
                item.add(new Label("rsTotal",     String.format("$%.2f", s.getTotalAmount())));
            }
        });

        // ── Activity log (ADMIN only) ──────────────────────────────
        WebMarkupContainer activitySection = new WebMarkupContainer("activitySection");
        activitySection.setVisible(isAdmin);
        activitySection.setOutputMarkupId(true);

        List<ActivityLogDto> activityLog = isAdmin
                ? apiClient.getActivityLog(ck)
                : Collections.emptyList();

        activitySection.add(new ListView<ActivityLogDto>("activityList", activityLog) {
            @Override protected void populateItem(ListItem<ActivityLogDto> item) {
                ActivityLogDto a = item.getModelObject();
                item.add(new Label("actAction",  a.getAction() != null ? a.getAction().replace("_"," ") : "")
                        .add(AttributeModifier.replace("class", "badge " + a.getActionBadgeClass())));
                item.add(new Label("actEntity",  a.getEntityName() != null ? a.getEntityName() : "—"));
                item.add(new Label("actDetails", a.getDetails()    != null ? a.getDetails()    : "—"));
                item.add(new Label("actTime",    a.getFormattedTime()));
            }
        });
        add(activitySection);
    }
}