package com.apu.hrms.web.bean;

import com.apu.hrms.entity.Room;
import com.apu.hrms.facade.RoomFacade;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

/**
 * Manager interface: view the 50 rooms and set nightly prices, either per
 * room (in-table row edit) or in bulk for a whole floor.
 */
@Named("roomPriceBean")
@ViewScoped
public class RoomPriceBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private RoomFacade roomFacade;

    private List<Room> rooms;

    private int bulkFloor = 1;
    private BigDecimal bulkPrice = new BigDecimal("250.00");

    @PostConstruct
    public void init() {
        rooms = roomFacade.findAllOrdered();
    }

    /** Row edit save (PrimeFaces p:dataTable editable rows). */
    public void onRowEdit(org.primefaces.event.RowEditEvent event) {
        Room room = (Room) event.getObject();
        if (room.getPricePerNight() == null
                || room.getPricePerNight().compareTo(BigDecimal.ZERO) < 0) {
            message(FacesMessage.SEVERITY_ERROR, "Price cannot be negative.");
            return;
        }
        roomFacade.edit(room);
        message(FacesMessage.SEVERITY_INFO,
                "Room " + room.getRoomNumber() + " price set to RM "
                + room.getPricePerNight() + " per night.");
    }

    public void applyFloorPrice() {
        if (bulkPrice == null || bulkPrice.compareTo(BigDecimal.ZERO) < 0) {
            message(FacesMessage.SEVERITY_ERROR, "Price cannot be negative.");
            return;
        }
        for (Room room : roomFacade.findByFloor(bulkFloor)) {
            room.setPricePerNight(bulkPrice);
            roomFacade.edit(room);
        }
        init();
        message(FacesMessage.SEVERITY_INFO,
                "All floor " + bulkFloor + " rooms set to RM " + bulkPrice + " per night.");
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public List<Room> getRooms() { return rooms; }
    public int getBulkFloor() { return bulkFloor; }
    public void setBulkFloor(int bulkFloor) { this.bulkFloor = bulkFloor; }
    public BigDecimal getBulkPrice() { return bulkPrice; }
    public void setBulkPrice(BigDecimal bulkPrice) { this.bulkPrice = bulkPrice; }
}
