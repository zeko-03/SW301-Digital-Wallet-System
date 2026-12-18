package com.team122.digitalwallet.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Home | Digital Wallet")
public class HomeView extends VerticalLayout {

    public HomeView() {

        setPadding(true);
        setSpacing(true);

        add(new H1("Welcome to Digital Wallet System"));

        add(new Paragraph(
                "Manage your digital wallet, transfer money and track transactions."
        ));

        add(new Paragraph(
                "The application is being prepared."
        ));
    }
}