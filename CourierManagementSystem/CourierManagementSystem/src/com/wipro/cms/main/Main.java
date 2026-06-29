package com.wipro.cms.main;
import java.util.ArrayList;
import com.wipro.cms.entity.CourierAgent;
import com.wipro.cms.entity.CourierParcel;
import com.wipro.cms.entity.ParcelUpdate;
import com.wipro.cms.service.CourierService;
import com.wipro.cms.util.AgentNotFoundException;
import com.wipro.cms.util.ParcelNotFoundException;
import com.wipro.cms.util.ParcelOperationException;
public class Main {
    public static void main(String[] args) {
        ArrayList<CourierAgent> agents = new ArrayList<>();
        agents.add(new CourierAgent("A001", "Ramesh", true));
        agents.add(new CourierAgent("A002", "Deepa", true));
        ArrayList<CourierParcel> parcels = new ArrayList<>();
        ArrayList<ParcelUpdate> updates = new ArrayList<>();
        CourierService service = new CourierService(agents, parcels, updates);
        try {
            service.bookParcel(new CourierParcel("P001", "Suresh", "Priya", null, "BOOKED"));
            service.assignParcelToAgent("P001", "A001");
            service.addParcelUpdate("P001", "2025-08-10", "Parcel received at warehouse");
            service.updateParcelStatus("P001", "IN_TRANSIT");
            service.addParcelUpdate("P001", "2025-08-11", "Parcel arrived at sorting facility");
            service.updateParcelStatus("P001", "OUT_FOR_DELIVERY");
            service.addParcelUpdate("P001", "2025-08-12", "Courier out for doorstep delivery");
            service.updateParcelStatus("P001", "DELIVERED");
            System.out.println("\n--- Parcel History ---");
            for (ParcelUpdate pu : service.getParcelHistory("P001")) {
                System.out.println("[" + pu.getUpdateId() + "] " + pu.getDate() + " : " + pu.getNotes());
            }
            System.out.println("\n--- Parcels Assigned to A001 ---");
            service.displayAgentParcels("A001");
            System.out.println("\n--- All Parcels ---");
            service.displayAllParcels();
        } catch (AgentNotFoundException | ParcelNotFoundException | ParcelOperationException ex) {
            System.out.println(ex.getMessage());
        }
    }
}
