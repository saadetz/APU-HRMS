package com.apu.hrms.web.bean;

import com.apu.hrms.entity.Payment;
import com.apu.hrms.service.ReportService;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import org.primefaces.model.chart.PieChartModel;

/**
 * Manager interface: the five reports, including a PrimeFaces pie chart of
 * the current room occupancy (additional feature: graphical reporting).
 */
@Named("reportBean")
@ViewScoped
public class ReportBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private ReportService reportService;

    private Map<String, Integer> occupancy;
    private Map<String, Integer> bookingSummary;
    private List<Object[]> housekeeping;
    private Map<String, BigDecimal> topCustomers;

    private Date revenueFrom;
    private Date revenueTo;
    private List<Payment> revenuePayments;
    private BigDecimal revenueTotal = BigDecimal.ZERO;

    private PieChartModel occupancyChart;

    @PostConstruct
    public void init() {
        occupancy = reportService.occupancySummary();
        bookingSummary = reportService.bookingSummary();
        housekeeping = reportService.housekeepingPerformance();
        topCustomers = reportService.topCustomers();

        // default revenue window: last 30 days
        Calendar cal = Calendar.getInstance();
        revenueTo = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, -30);
        revenueFrom = cal.getTime();
        runRevenueReport();

        occupancyChart = new PieChartModel();
        for (Map.Entry<String, Integer> e : occupancy.entrySet()) {
            occupancyChart.set(e.getKey(), e.getValue());
        }
        occupancyChart.setTitle("Room Occupancy");
        occupancyChart.setLegendPosition("e");
        occupancyChart.setShowDataLabels(true);
    }

    public void runRevenueReport() {
        revenuePayments = reportService.revenueReport(revenueFrom, revenueTo);
        revenueTotal = reportService.revenueTotal(revenuePayments);
    }

    // ---------- getters / setters ----------
    public Map<String, Integer> getOccupancy() { return occupancy; }
    public Map<String, Integer> getBookingSummary() { return bookingSummary; }
    public List<Object[]> getHousekeeping() { return housekeeping; }
    public Map<String, BigDecimal> getTopCustomers() { return topCustomers; }
    public Date getRevenueFrom() { return revenueFrom; }
    public void setRevenueFrom(Date revenueFrom) { this.revenueFrom = revenueFrom; }
    public Date getRevenueTo() { return revenueTo; }
    public void setRevenueTo(Date revenueTo) { this.revenueTo = revenueTo; }
    public List<Payment> getRevenuePayments() { return revenuePayments; }
    public BigDecimal getRevenueTotal() { return revenueTotal; }
    public PieChartModel getOccupancyChart() { return occupancyChart; }
}
