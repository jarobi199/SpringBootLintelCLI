package io.lintel.model;

import io.lintel.enums.Trade;
import io.lintel.interfaces.Summarizable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "vendors")
public class Vendor implements Summarizable {
    @Id
    private String id;
    private String userId;
    private String name;
    private Trade trade;
    private String phone;
    private String email;
    private String notes;
    private boolean retired;

    public Vendor() {
        //No argument constructor
    }

    public Vendor(String userId, String name, Trade trade, String phone, String email, String notes, boolean retired) {
        this.userId = userId;
        this.name = name;
        this.trade = trade;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.retired = retired;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Trade getTrade() {
        return trade;
    }

    public void setTrade(Trade trade) {
        this.trade = trade;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isRetired() {
        return retired;
    }

    public void setRetired(boolean retired) {
        this.retired = retired;
    }

    @Override
    public String getLabel() {
        return name + (retired ? " (RETIRED)" : "");
    }
}


