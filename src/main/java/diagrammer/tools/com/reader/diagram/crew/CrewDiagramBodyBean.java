/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.diagram.crew;

import com.opencsv.bean.CsvBindByPosition;
import org.apache.commons.lang3.StringUtils;

/**
 * This represents a tab separated String in Bean form. Directly copied from the code are the annotated bindings:
 * NB - Columns 0, 1 and 2 ignored as they contain only header data.
 * 
 * <pre>
    @CsvBindByPosition(position = 3)
    private String traction;
    @CsvBindByPosition(position = 4)
    private String activity;
    @CsvBindByPosition(position = 5)
    private String location;
    @CsvBindByPosition(position = 6)
    private String arr;
    @CsvBindByPosition(position = 7)
    private String dep;
    @CsvBindByPosition(position = 8)
    private String wttid;
    @CsvBindByPosition(position = 9)
    private String route;
    @CsvBindByPosition(position = 10)
    private String gsmr;
    @CsvBindByPosition(position = 11)
    private String cross;
    @CsvBindByPosition(position = 12)
    private String refs;
 * </pre>
 * 
 * @author User
 */
public class CrewDiagramBodyBean {

    /* Example of data being parsed	
    
    	Turn No	Loco/	Acti	Train Working	Train	GSMR	Cross	Days
	Unit	vity	Arr	Dep	Id	Rte	Code	Refs
	-----------------------------------------------------------------------------------------
	LTP  BR  2
		DVR 							SX
	On	02.58		TAXI	BristolTM		03.13						
	Off	11.29			StkeGffrd	03.43							
	Hrs	8:31											
			800/9	MOB									
	Days	SX			StkeGffrd		04+13	5A01		70768	DOO		
	From	16/12/2019			Btl Pkway	04+16	04+33	5A01		70768	DOO		
	To	15/05/2020			BristolTM	04+45	05.25	1A01	Box	52157			
	 	 			Reading	06.30	06.33	1A01		52157			
	 	 			Paddingtn	06.59							
	 	 		IMM									
	 	 											
	 	 		BREAK		07.10	07.40						
	 	 											
	 	 	802/10	CA									
	 	 			Paddingtn		08.04	1C72		79879			
	 	 			(To Penzance)				
	 	 			Reading	08.27	08.29	1C72	Nby	79879			
	 	 			ExeterStD	10.07							
	 	 		RELD	PZ 74					
	 	 											
	 	 		REFRSH	ExeterStD		10.27	1S45					
	 	 			BristolTM	11.24							
	 	 							
 
	Routes	SCL ZAU ZEA ZFR ZGP ZHA ZHP ZHQ	Circuit			Lodge Turn

     */
    @CsvBindByPosition(position = 3)
    private String traction;
    @CsvBindByPosition(position = 4)
    private String activity;
    @CsvBindByPosition(position = 5)
    private String location;
    @CsvBindByPosition(position = 6)
    private String arr;
    @CsvBindByPosition(position = 7)
    private String dep;
    @CsvBindByPosition(position = 8)
    private String wttid;
    @CsvBindByPosition(position = 9)
    private String route;
    @CsvBindByPosition(position = 10)
    private String gsmr;
    @CsvBindByPosition(position = 11)
    private String cross;
    @CsvBindByPosition(position = 12)
    private String refs;

    /**
     * @return the traction
     */
    public String getTraction() {
        return StringUtils.defaultString(traction,"");
    }

    /**
     * @param traction the traction to set
     */
    public void setTraction(String traction) {
        this.traction = StringUtils.defaultString(traction,"");
    }

    /**
     * @return the activity
     */
    public String getActivity() {
        return StringUtils.defaultString(activity,"");
    }

    /**
     * @param activity the activity to set
     */
    public void setActivity(String activity) {
        this.activity = StringUtils.defaultString(activity,"");
    }

    /**
     * @return the location
     */
    public String getLocationOrNote() {
        return StringUtils.defaultString(location,"");
    }

    /**
     * @param location the location to set
     */
    public void setLocation(String location) {
        this.location = StringUtils.defaultString(location,"");
    }

    /**
     * @return the arr
     */
    public String getArr() {
        return StringUtils.defaultString(arr,"");
    }

    /**
     * @param arr the arr to set
     */
    public void setArr(String arr) {
        this.arr = StringUtils.defaultString(arr,"");
    }

    /**
     * @return the dep
     */
    public String getDep() {
        return StringUtils.defaultString(dep,"");
    }

    /**
     * @param dep the dep to set
     */
    public void setDep(String dep) {
        this.dep = StringUtils.defaultString(dep,"");
    }

    /**
     * @return the wttid
     */
    public String getWttid() {
        return StringUtils.defaultString(wttid,"");
    }

    /**
     * @param wttid the wttid to set
     */
    public void setWttid(String wttid) {
        this.wttid = StringUtils.defaultString(wttid,"");
    }

    /**
     * @return the route
     */
    public String getRoute() {
        return StringUtils.defaultString(route,"");
    }

    /**
     * @param route the route to set
     */
    public void setRoute(String route) {
        this.route = StringUtils.defaultString(route,"");
    }

    /**
     * @return the gsmr
     */
    public String getGsmr() {
        return StringUtils.defaultString(gsmr,"");
    }

    /**
     * @param gsmr the gsmr to set
     */
    public void setGsmr(String gsmr) {
        this.gsmr = StringUtils.defaultString(gsmr,"");
    }

    /**
     * @return the cross
     */
    public String getCross() {
        return StringUtils.defaultString(cross,"");
    }

    /**
     * @param cross the cross to set
     */
    public void setCross(String cross) {
        this.cross = StringUtils.defaultString(cross,"");
    }

    /**
     * @return the refs
     */
    public String getRefs() {
        return StringUtils.defaultString(refs,"");
    }

    /**
     * @param refs the refs to set
     */
    public void setRefs(String refs) {
        this.refs = StringUtils.defaultString(refs,"");
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append(StringUtils.defaultString(getTraction()))
                .append("\t")
                .append(StringUtils.defaultString(getActivity()))
                .append("\t")
                .append(StringUtils.defaultString(StringUtils.rightPad(getLocationOrNote(), 9)))
                .append("\t")
                .append(StringUtils.defaultString(StringUtils.rightPad(getArr(), 5)))
                .append("\t")
                .append(StringUtils.defaultString(getDep()))
                .append("\t")
                .append(StringUtils.defaultString(StringUtils.rightPad(getWttid(), 5)))
                .append("\t")
                .append(StringUtils.defaultString(getRoute()))
                .append("\t")
                .append(StringUtils.defaultString(getGsmr()))
                .append("\t")
                .append(StringUtils.defaultString(getCross()))
                .append("\t")
                .append(StringUtils.defaultString(getRefs()));

        return StringUtils.defaultString(sb.toString());
    }
}
