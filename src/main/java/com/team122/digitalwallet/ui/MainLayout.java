package com.team122.digitalwallet.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;

@Layout
public class MainLayout extends AppLayout {

    public MainLayout() {

        DrawerToggle toggle = new DrawerToggle();

        H1 title = new H1("Digital Wallet System");
        title.getStyle()
                .set("font-size", "var(--lumo-font-size-xl)")
                .set("margin", "0");

        addToNavbar(toggle, title);

        SideNav navigation = new SideNav();

        navigation.addItem(
                new SideNavItem("Home", "")
        );

        addToDrawer(navigation);
    }
}