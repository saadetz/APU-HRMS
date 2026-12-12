package com.apu.hrms.facade;

import com.apu.hrms.entity.Room;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * Database access API for the ROOM table.
 */
@Stateless
public class RoomFacade extends AbstractFacade<Room> {

    @PersistenceContext(unitName = "APU-HRMS-PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public RoomFacade() {
        super(Room.class);
    }

    public List<Room> findAllOrdered() {
        return em.createNamedQuery("Room.findAll", Room.class).getResultList();
    }

    public List<Room> findByFloor(int floorNo) {
        return em.createNamedQuery("Room.findByFloor", Room.class)
                .setParameter("floorNo", floorNo)
                .getResultList();
    }

    public List<Room> findByStatus(Room.RoomStatus status) {
        return em.createNamedQuery("Room.findByStatus", Room.class)
                .setParameter("status", status)
                .getResultList();
    }
}
