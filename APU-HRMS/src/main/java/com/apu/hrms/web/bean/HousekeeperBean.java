package com.apu.hrms.web.bean;

import com.apu.hrms.entity.CleaningTask;
import com.apu.hrms.entity.Feedback;
import com.apu.hrms.facade.FeedbackFacade;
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
 * Housekeeper interface: check assigned tasks, mark them Completed, and
 * write feedback (all housekeeper feedback is viewable, as required).
 */
@Named("housekeeperBean")
@ViewScoped
public class HousekeeperBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private HousekeepingService housekeepingService;

    @EJB
    private FeedbackFacade feedbackFacade;

    @Inject
    private SessionUserBean sessionUser;

    private List<CleaningTask> myTasks;
    private List<Feedback> allHousekeeperFeedback;
    private String newFeedback;

    @PostConstruct
    public void init() {
        load();
    }

    private void load() {
        myTasks = housekeepingService.findByHousekeeper(sessionUser.getCurrentUser());
        allHousekeeperFeedback =
                feedbackFacade.findByType(Feedback.FeedbackType.HOUSEKEEPER_FEEDBACK);
    }

    public void complete(CleaningTask task) {
        housekeepingService.complete(task);
        message(FacesMessage.SEVERITY_INFO, "Task for room "
                + task.getRoom().getRoomNumber() + " marked as Completed.");
        load();
    }

    public void submitFeedback() {
        if (newFeedback == null || newFeedback.trim().length() < 3) {
            message(FacesMessage.SEVERITY_ERROR,
                    "Feedback must be at least 3 characters.");
            return;
        }
        Feedback f = new Feedback();
        f.setAuthor(sessionUser.getCurrentUser());
        f.setType(Feedback.FeedbackType.HOUSEKEEPER_FEEDBACK);
        f.setMessage(newFeedback.trim());
        feedbackFacade.create(f);
        newFeedback = null;
        message(FacesMessage.SEVERITY_INFO, "Feedback submitted. Thank you!");
        load();
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public List<CleaningTask> getMyTasks() { return myTasks; }
    public List<Feedback> getAllHousekeeperFeedback() { return allHousekeeperFeedback; }
    public String getNewFeedback() { return newFeedback; }
    public void setNewFeedback(String newFeedback) { this.newFeedback = newFeedback; }
}
