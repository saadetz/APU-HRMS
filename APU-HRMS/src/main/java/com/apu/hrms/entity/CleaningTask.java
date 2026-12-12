package com.apu.hrms.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

/**
 * A cleaning task assigned by counter staff to an available housekeeper.
 * Housekeepers see their own tasks and mark them Completed, which also
 * flips the room status back to AVAILABLE (see HousekeepingService).
 */
@Entity
@Table(name = "CLEANING_TASK")
@NamedQueries({
    @NamedQuery(name = "CleaningTask.findAll",
            query = "SELECT t FROM CleaningTask t ORDER BY t.assignedAt DESC"),
    @NamedQuery(name = "CleaningTask.findByHousekeeper",
            query = "SELECT t FROM CleaningTask t WHERE t.housekeeper = :housekeeper ORDER BY t.status DESC, t.assignedAt DESC"),
    @NamedQuery(name = "CleaningTask.findPendingByHousekeeper",
            query = "SELECT t FROM CleaningTask t WHERE t.housekeeper = :housekeeper AND t.status = :status ORDER BY t.assignedAt"),
    @NamedQuery(name = "CleaningTask.countCompletedPerHousekeeper",
            query = "SELECT t.housekeeper.fullName, COUNT(t) FROM CleaningTask t "
                  + "WHERE t.status = :status GROUP BY t.housekeeper.fullName ORDER BY COUNT(t) DESC")
})
public class CleaningTask implements Serializable {

    public enum TaskStatus { ASSIGNED, COMPLETED }

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "ROOM_ID", nullable = false)
    private Room room;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "HOUSEKEEPER_ID", nullable = false)
    private AppUser housekeeper;

    /** Counter staff who assigned the task. */
    @ManyToOne
    @JoinColumn(name = "ASSIGNED_BY_ID")
    private AppUser assignedBy;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 15)
    private TaskStatus status = TaskStatus.ASSIGNED;

    @Column(name = "NOTES", length = 255)
    private String notes;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ASSIGNED_AT")
    private Date assignedAt = new Date();

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COMPLETED_AT")
    private Date completedAt;

    public CleaningTask() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public AppUser getHousekeeper() { return housekeeper; }
    public void setHousekeeper(AppUser housekeeper) { this.housekeeper = housekeeper; }
    public AppUser getAssignedBy() { return assignedBy; }
    public void setAssignedBy(AppUser assignedBy) { this.assignedBy = assignedBy; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Date getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Date assignedAt) { this.assignedAt = assignedAt; }
    public Date getCompletedAt() { return completedAt; }
    public void setCompletedAt(Date completedAt) { this.completedAt = completedAt; }

    @Override
    public int hashCode() {
        return (id != null ? id.hashCode() : 0);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof CleaningTask)) {
            return false;
        }
        CleaningTask other = (CleaningTask) object;
        return !((this.id == null && other.id != null)
                || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "CleaningTask #" + id;
    }
}
