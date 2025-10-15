package assignment2; 
import java.util.*; 
import java.time.*; 
public class IoTMonitoringSystem { 
// Entity Classes (Inner Classes) 
private class Device { 
String id, name; 
List<Sensor> sensors = new ArrayList<>(); 
Device(String id, String name) { this.id = id; this.name = name; } 
void addSensor(Sensor sensor) { sensors.add(sensor); } 
} 
private class Sensor { 
String id, type; 
Device device; 
Threshold threshold; 
List<Reading> readings = new ArrayList<>(); 
Sensor(String id, String type, Device device) { 
this.id = id; this.type = type; this.device = device; 
device.addSensor(this); 
} 
} 
private class Threshold { 
double minValue, maxValue; 
String severity; 
Threshold(double min, double max, String severity){ 
this.minValue=min; this.maxValue=max; this.severity=severity; 
} 
boolean isBreach(double val){ return val<minValue || val>maxValue; } 
} 
private class Reading { 
LocalDateTime time; 
double value; 
Sensor sensor; 
Reading(double value, Sensor sensor){ 
this.time = LocalDateTime.now(); 
this.value = value; this.sensor = sensor; 
} 
}
private class Alert { 
String id, severity, status; 
Reading reading; 
Threshold threshold; 
Alert(String id, Reading reading, Threshold threshold, String severity){ 
this.id = id; 
this.reading = reading; 
this.threshold = threshold; 
this.severity = severity; 
this.status = "New"; 
} 
void acknowledge() { status = "Acknowledged"; } 
void resolve(){ status = "Resolved"; } 
} 
private class MaintenanceTicket { 
String id, status, notes = ""; 
Alert alert; 
List<TechnicianAction> actions = new ArrayList<>(); 
MaintenanceTicket(String id, Alert alert){ this.id = id; this.alert = alert; this.status = "Open"; } 
void addAction(String techName, String note){ 
actions.add(new TechnicianAction(techName, note)); 
} 
void close(){ 
if(actions.size()>0){ status="Closed"; } 
else{ System.out.println("Cannot close without technician action!"); } 
} 
} 
private class TechnicianAction { 
String techName, log; 
TechnicianAction(String techName, String log){ 
	this.techName = techName; this.log = log; 
	} 
	} 
	// Data Collections 
	Map<String, Device> devices = new HashMap<>(); 
	Map<String, Sensor> sensors = new HashMap<>(); 
	Map<String, Alert> alerts = new HashMap<>(); 
	Map<String, MaintenanceTicket> tickets = new HashMap<>(); 
	// Main Menu 
	public static void main(String[] args) { 
	new IoTMonitoringSystem().run(); 
	} 
	void run(){ 
	Scanner sc = new Scanner(System.in); 
	while(true){ 
	System.out.println("\n--- IoT Device Monitoring & Alerts ---"); 
	System.out.println("1.Add Device 2.Add Sensor 3.Set Threshold 4.Ingest Reading 5.Generate Alert\n6.Acknowledge Alert 7.Create Ticket 8.Close Ticket 9.Alert List 10.Ticket Details 11.Exit"); 
	int ch = sc.nextInt(); sc.nextLine(); 
	if(ch==1){ addDevice(sc); } 
	else if(ch==2){ addSensor(sc); } 
	else if(ch==3){ setThreshold(sc); } 
	else if(ch==4){ ingestReading(sc); } 
	else if(ch==5){ generateAlert(sc); } 
	else if(ch==6){ acknowledgeAlert(sc); } 
	else if(ch==7){ createTicket(sc); } 
	else if(ch==8){ closeTicket(sc); } 
	else if(ch==9){ showAlerts(); } 
	else if(ch==10){ showTickets(); } 
	else if(ch==11){ break;} 
	} 
	} 
	// Menu Actions (Implementations follow business rules with validations) 
	void addDevice(Scanner sc){ 
	System.out.print("Device ID: "); String id = sc.nextLine(); 
	System.out.print("Device Name: "); String name = sc.nextLine(); 
	if(devices.containsKey(id)){System.out.println("ID exists!"); return;} 
	devices.put(id, new Device(id,name)); 
	} 
	void addSensor(Scanner sc){ 
	System.out.print("Sensor ID: "); String id=sc.nextLine(); 
	System.out.print("Type: "); String type=sc.nextLine(); 
	System.out.print("Device ID: "); String devId=sc.nextLine(); 
	Device dev=devices.get(devId); 
	if(dev==null){ System.out.println("Device not found!"); return; } 
	Sensor s=new Sensor(id,type,dev); sensors.put(id,s); 
	} 
	void setThreshold(Scanner sc){ 
	System.out.print("Sensor ID: "); String sid=sc.nextLine(); 
	Sensor s=sensors.get(sid); 
	if(s==null){System.out.println("Sensor not found!");return;} 
	System.out.print("Min Value: "); double min=sc.nextDouble(); 
	System.out.print("Max Value: "); double max=sc.nextDouble(); sc.nextLine(); 
	System.out.print("Severity: "); String sev=sc.nextLine(); 
	s.threshold = new Threshold(min,max,sev); 
	} 
	void ingestReading(Scanner sc){ 
	System.out.print("Sensor ID: "); String sid=sc.nextLine(); 
	Sensor s=sensors.get(sid); 
	if(s==null){ System.out.println("Sensor not found!"); return; } 
	System.out.print("Value: "); double value=sc.nextDouble(); sc.nextLine(); 
	Reading r=new Reading(value,s); 
	s.readings.add(r); 
	System.out.println("Reading recorded."); 
	} 
	void generateAlert(Scanner sc){ 
	System.out.print("Sensor ID: "); String sid = sc.nextLine(); 
	Sensor s = sensors.get(sid); 
	if(s==null || s.readings.isEmpty() || s.threshold==null){ 
	System.out.println("Sensor or reading or threshold not found!"); return; 
	} 
	Reading r=s.readings.get(s.readings.size()-1); 
	if(s.threshold.isBreach(r.value)){ 
	String aid = "AL"+alerts.size(); 
	Alert a = new Alert(aid, r, s.threshold, s.threshold.severity); 
	alerts.put(aid,a); 
	System.out.println("Alert Generated. ID: "+aid); 
	} else System.out.println("No breach."); 
	} 
	void acknowledgeAlert(Scanner sc){ 
	System.out.print("Alert ID: "); String aid=sc.nextLine(); 
	Alert a=alerts.get(aid); 
	if(a==null){System.out.println("Alert not found!");return;} 
	a.acknowledge(); 
	System.out.println("Alert acknowledged."); 
	} 
	void createTicket(Scanner sc){ 
	System.out.print("Alert ID: "); String aid=sc.nextLine(); 
	Alert a=alerts.get(aid); 
	if(a==null || !"Acknowledged".equals(a.status)){ System.out.println("Alert must be acknowledged!"); 
	return; } 
	String tid="T"+tickets.size(); 
	tickets.put(tid, new MaintenanceTicket(tid,a)); 
	System.out.println("Ticket Created. ID: "+tid); 
	} 
	void closeTicket(Scanner sc){ 
	System.out.print("Ticket ID: "); String tid=sc.nextLine(); 
	MaintenanceTicket t = tickets.get(tid); 
	if(t==null){System.out.println("Ticket not found!"); return;} 
	System.out.print("Technician Name: "); String name=sc.nextLine(); 
	System.out.print("Action Log: "); String log=sc.nextLine(); 
	t.addAction(name, log); 
	t.close(); 
	t.alert.resolve(); 
	System.out.println("Ticket closed if technician action logged."); 
	} 
	void showAlerts(){ 
	System.out.println("Live Alerts:"); 
	for(Alert a: alerts.values()){ 
	System.out.println(a.id+" | Sev: "+a.severity+" | Status: "+a.status+" | Sensor: "+a.reading.sensor.id+" | Value: "+a.reading.value); 
	} 
	} 
	void showTickets(){ 
	for(MaintenanceTicket t: tickets.values()){ 
	System.out.println("Ticket "+t.id+", Status: "+t.status+", Alert:"+t.alert.id); 
	for(TechnicianAction act: t.actions){ 
	System.out.println(" Action by "+act.techName+": "+act.log); 
	} 
	}}}
