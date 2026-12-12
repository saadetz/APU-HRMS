package com.apu.hrms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

/**
 * One of the hotel's 50 rooms (5 floors x 10 rooms). Room numbers follow the
 * pattern floor * 100 + room, i.e. 101-110 ... 501-510. The default nightly
 * price is RM 250 and can be changed by managers.
 */
@Entity
@Table(name = "ROOM", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"ROOM_NUMBER"})
})
@NamedQueries({
    @NamedQuery(name = "Room.findAll",
            query = "SELECT r FROM Room r ORDER BY r.roomNumber"),
    @NamedQuery(name = "Room.findByFloor",
            query = "SELECT r FROM Room r WHERE r.floorNo = :floorNo ORDER BY r.roomNumber"),
    @NamedQuery(name = "Room.findByStatus",
            query = "SELECT r FROM Room r WHERE r.status = :status ORDER BY r.roomNumber")
})
public class Room implements Serializable {

    public enum RoomStatus { AVAILABLE, OCCUPIED, CLEANING }

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "ROOM_NUMBER", nullable = false)
    private Integer roomNumber;

    @NotNull
    @Column(name = "FLOOR_NO", nullable = false)
    private Integer floorNo;

    @NotNull
    @DecimalMin(value = "0.00", message = "Price cannot be negative")
    @Column(name = "PRICE_PER_NIGHT", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight = new BigDecimal("250.00");

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 15)
    private RoomStatus status = RoomStatus.AVAILABLE;

    public Room() {
    }

    public Room(Integer roomNumber, Integer floorNo, BigDecimal pricePerNight) {
        this.roomNumber = roomNumber;
        this.floorNo = floorNo;
        this.pricePerNight = pricePerNight;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getRoomNumber() { return roomNumber; }
    public void setRoomNumber(Integer roomNumber) { this.roomNumber = roomNumber; }
    public Integer getFloorNo() { return floorNo; }
    public void setFloorNo(Integer floorNo) { this.floorNo = floorNo; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }

    @Override
    public int hashCode() {
        return (id != null ? id.hashCode() : 0);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Room)) {
            return false;
        }
        Room other = (Room) object;
        return !((this.id == null && other.id != null)
                || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "Room " + roomNumber;
    }
}
