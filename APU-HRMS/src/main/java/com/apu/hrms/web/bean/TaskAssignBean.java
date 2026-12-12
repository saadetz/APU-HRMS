package com.apu.hrms.web.bean;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.CleaningTask;
import com.apu.hrms.entity.Room;
import com.apu.hrms.facade.RoomFacade;
import com.apu.hrms.service.HousekeepingService;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

/**
 * Counter staff interface: assign cleaning tasks for rooms awaiting cleaning
 * to housekeepers that are currently available.
 */
@Named("taskAssignBean")
@ViewScoped
public class TaskAssignBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private HousekeepingService housekeepingService;

    @EJB
    private RoomFacade roomFacade;

    @Inject
    private SessionUserBean sessionUser;

    private List<CleaningTask> tasks;
    private List<Room> roomsToClean;
    private List<AppUser> availableHousekeepers;

    private Long roomId;
    private Long housekeeperId;
    private String notes;

    @PostConstruct
    public void init() {
        load();
    }

    private void load() {
        tasks = housekeepingService.findAll();
        roomsToClean = roomFacade.findByStatus(Room.RoomStatus.CLEANING);
        availableHousekeepers = housekeepingService.findAvailableHousekeepers();
    }

    public void assign() {
        Room room = roomFacade.find(roomId);
        AppUser housekeeper = null;
        for (AppUser hk : availableHousekeepers) {
            if (hk.getId().equals(housekeeperId)) {
                housekeeper = hk;
            }
        }
        if (room == null || housekeeper == null) {
            message(FacesMessage.SEVERITY_ERROR,
                    "Please select a room and an available housekeeper.");
            return;
        }
        try {
            housekeepingService.assign(room, housekeeper,
                    sessionUser.getCurrentUser(), notes);
            message(FacesMessage.SEVERITY_INFO, "Room " + room.getRoomNumber()
                    + " assigned to " + housekeeper.getFullName() + ".");
            roomId = housekeeperId = null;
            notes = null;
            load();
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public List<CleaningTask> getTasks() { return tasks; }
    public List<Room> getRoomsToClean() { return roomsToClean; }
    public List<AppUser> getAvailableHousekeepers() { return availableHousekeepers; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public Long getHousekeeperId() { return housekeeperId; }
    public void setHousekeeperId(Long housekeeperId) { this.housekeeperId = housekeeperId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
