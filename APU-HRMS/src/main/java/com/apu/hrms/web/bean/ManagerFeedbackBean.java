package com.apu.hrms.web.bean;

import com.apu.hrms.entity.Feedback;
import com.apu.hrms.facade.FeedbackFacade;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

/**
 * Manager interface: view all housekeeper feedback and customer comments.
 */
@Named("managerFeedbackBean")
@ViewScoped
public class ManagerFeedbackBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private FeedbackFacade feedbackFacade;

    private List<Feedback> allFeedback;
    private String typeFilter = "ALL";

    @PostConstruct
    public void init() {
        load();
    }

    public void load() {
        if ("ALL".equals(typeFilter)) {
            allFeedback = feedbackFacade.findAllOrdered();
        } else {
            allFeedback = feedbackFacade.findByType(
                    Feedback.FeedbackType.valueOf(typeFilter));
        }
    }

    public List<Feedback> getAllFeedback() { return allFeedback; }
    public String getTypeFilter() { return typeFilter; }
    public void setTypeFilter(String typeFilter) { this.typeFilter = typeFilter; }
}
