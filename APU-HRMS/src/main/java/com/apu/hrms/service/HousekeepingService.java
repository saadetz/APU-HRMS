package com.apu.hrms.service;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.CleaningTask;
import com.apu.hrms.entity.Room;
import com.apu.hrms.facade.AppUserFacade;
import com.apu.hrms.facade.CleaningTaskFacade;
import com.apu.hrms.facade.RoomFacade;
import com.apu.hrms.entity.Role;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 * Business tier: cleaning-task workflow. Counter staff assign tasks to
 * housekeepers that are currently "available" (no pending task); the
 * housekeeper completes the task, which releases the room back to AVAILABLE.
 */
@Stateless
public class HousekeepingService {

    @EJB
    private CleaningTaskFacade taskFacade;

    @EJB
    private RoomFacade roomFacade;

    @EJB
    private AppUserFacade userFacade;

    /** Housekeepers with no pending (ASSIGNED) task right now. */
    public List<AppUser> findAvailableHousekeepers() {
        List<AppUser> available = new ArrayList<>();
        for (AppUser hk : userFacade.findByRole(Role.HOUSEKEEPER)) {
            if (taskFacade.findPendingByHousekeeper(hk).isEmpty()) {
                available.add(hk);
            }
        }
        return available;
    }

    public CleaningTask assign(Room room, AppUser housekeeper, AppUser assignedBy,
                               String notes) {
        if (!taskFacade.findPendingByHousekeeper(housekeeper).isEmpty()) {
            throw new IllegalArgumentException(
                    housekeeper.getFullName() + " already has a pending task.");
        }
        CleaningTask task = new CleaningTask();
        task.setRoom(room);
        task.setHousekeeper(housekeeper);
        task.setAssignedBy(assignedBy);
        task.setNotes(notes);
        task.setStatus(CleaningTask.TaskStatus.ASSIGNED);
        taskFacade.create(task);
        return task;
    }

    /** Housekeeper marks the task Completed; the room becomes AVAILABLE again. */
    public void complete(CleaningTask task) {
        CleaningTask fresh = taskFacade.find(task.getId());
        if (fresh.getStatus() == CleaningTask.TaskStatus.COMPLETED) {
            return;
        }
        fresh.setStatus(CleaningTask.TaskStatus.COMPLETED);
        fresh.setCompletedAt(new Date());
        taskFacade.edit(fresh);

        Room room = fresh.getRoom();
        if (room.getStatus() == Room.RoomStatus.CLEANING) {
            room.setStatus(Room.RoomStatus.AVAILABLE);
            roomFacade.edit(room);
        }
    }

    public List<CleaningTask> findAll() {
        return taskFacade.findAllOrdered();
    }

    public List<CleaningTask> findByHousekeeper(AppUser housekeeper) {
        return taskFacade.findByHousekeeper(housekeeper);
    }
}
