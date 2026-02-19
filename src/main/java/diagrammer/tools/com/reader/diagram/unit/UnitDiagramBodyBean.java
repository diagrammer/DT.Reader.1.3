/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.diagram.unit;

import com.opencsv.bean.CsvBindByPosition;
import org.apache.commons.lang3.StringUtils;

/**
 * A 'Bean' object which is dynamically created from OpenCSV to store each line in the diagram
 * @author User
 */
public class UnitDiagramBodyBean {

    /* Example of data being parsed	
    Location	Arr.	Dep.	Actvy	I.D.	Miles	Coupled
				Route
	SPM HST D		05+35		5G99	39.00	651(1)
							353(2)\560(3)
	(Via Rhubarb Curve)
	Gloucestr	06+44		DETACH			
	Gloucestr		07.06	Charf	2A99	78.00	560(1)\353(2)
	BristolTM	08.01	08.12	Box	2A99	119.10	353(1)\560(2)
	Swindon	09.02	09.38		2G82	155.72	560(1)\353(2)
	Gloucestr	10.28	10.35		2G82	162.22	353(1)\560(2)
	Cheltnham	10.46	10+50		5B92	162.41	353(1)\560(2)
	Alstn Sdg	10+52	11+16		5B92	162.60	560(1)\353(2)
	Cheltnham	11+18	11.20		2B92	169.10	560(1)\353(2)
	Gloucestr	11.30		DETACH			
	Gloucestr		11.34		2B92	205.72	
	Swindon	12.22	13.38		2G85	242.34	
	Gloucestr	14.27	14.34		2G85	248.84	
	Cheltnham	14.45	14+48		5B96	249.03	
	Alstn Sdg	14+50	15+15		5B96	249.22	
	Cheltnham	15+17	15.20		2B96	255.72	
	Gloucestr	15.30	15.34		2B96	292.34	
	Swindon	16.22	17.54		2G89	328.96	
	Gloucestr	18.48	18.54		2G89	335.46	
	Cheltnham	19.03	19+05		5B97	335.65	
	Alstn Sdg	19+07	19+56		5B97	335.84	
	Cheltnham	19+58	20.01		2B97	342.34	
	Gloucestr	20.10	20.13		2B97	378.96	
	Swindon	21.02	21.54		2G93	415.58	
	Gloucestr	22.43	22.52		2G93	422.08	
	Cheltnham	23.02	23+11		5G93	428.58	
	Gloucestr	23+27		CLEAN			
				WATER			
	Gloucestr		00+15		5G93	429.08	
	GlosterCS	00+26		STABLD			
     */
    @CsvBindByPosition(position = 1)
    private String locationOrNote;
    @CsvBindByPosition(position = 2)
    private String arrival;
    @CsvBindByPosition(position = 3)
    private String departure;
    @CsvBindByPosition(position = 4)
    private String activityOrRoute;
    @CsvBindByPosition(position = 5)
    private String wttid;
    @CsvBindByPosition(position = 6)
    private String miles;
    @CsvBindByPosition(position = 7)
    private String coupled;

    /**
     * @return the locationOrNote
     */
    public String getLocationOrNote() {
        return StringUtils.defaultString(StringUtils.defaultString(this.locationOrNote));
    }

    /**
     * @param locationOrNote the locationOrNote to set
     */
    public void setLocationOrNote(String locationOrNote) {
        this.locationOrNote = locationOrNote;
    }

    /**
     * @return the arrival
     */
    public String getArrival() {
        return StringUtils.defaultString(StringUtils.defaultString(this.arrival));
    }

    /**
     * @param arrival the arrival to set
     */
    public void setArrival(String arrival) {
        this.arrival = arrival;
    }

    /**
     * @return the departure
     */
    public String getDeparture() {
        return StringUtils.defaultString(departure);
    }

    /**
     * @param departure the departure to set
     */
    public void setDeparture(String departure) {
        this.departure = departure;
    }

    /**
     * @return the activityOrRoute
     */
    public String getActivityOrRoute() {
        return StringUtils.defaultString(StringUtils.defaultString(activityOrRoute));
    }

    /**
     * @param activityOrRoute the activityOrRoute to set
     */
    public void setActivityOrRoute(String activityOrRoute) {
        this.activityOrRoute = activityOrRoute;
    }

    /**
     * @return the wttid
     */
    public String getWttid() {
        return StringUtils.defaultString(wttid);
    }

    /**
     * @param wttid the wttid to set
     */
    public void setWttid(String wttid) {
        this.wttid = wttid;
    }

    /**
     * @return the miles
     */
    public String getMiles() {
        return StringUtils.defaultString(miles);
    }

    /**
     * @param miles the miles to set
     */
    public void setMiles(String miles) {
        this.miles = miles;
    }

    /**
     * @return the coupled
     */
    public String getCoupled() {
        return StringUtils.defaultString(coupled);
    }

    /**
     * @param coupled the coupled to set
     */
    public void setCoupled(String coupled) {
        this.coupled = coupled;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append(StringUtils.defaultString(getLocationOrNote()))
                .append("\t\t")
                .append(StringUtils.defaultString(getArrival()))
                .append("\t")
                .append(StringUtils.defaultString(getDeparture()))
                .append("\t")
                .append(StringUtils.defaultString(getWttid()));

        return StringUtils.defaultString(sb.toString());
    }
    
    public boolean hasWttid() {
        return StringUtils.isNotBlank(wttid);
    }
    
    public boolean hasArrival() {
        return StringUtils.isNotBlank(arrival);
    }
    
    public boolean hasDeparture() {
        return StringUtils.isNotBlank(departure);
    }
    
    public boolean hasDwell() {
        return hasArrival() && hasDeparture();
    }
    
    public boolean hasActivity() {
        return StringUtils.isNotBlank(activityOrRoute);
    }
}
