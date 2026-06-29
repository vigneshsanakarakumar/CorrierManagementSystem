package com.wipro.cms.service;
import java.util.ArrayList;
import java.util.UUID;
import com.wipro.cms.entity.CourierAgent;
import com.wipro.cms.entity.CourierParcel;
import com.wipro.cms.entity.ParcelUpdate;
import com.wipro.cms.util.AgentNotFoundException;
import com.wipro.cms.util.ParcelNotFoundException;
import com.wipro.cms.util.ParcelOperationException;
public class CourierService {
    private ArrayList<CourierAgent> agents;
    private ArrayList<CourierParcel> parcels;
    private ArrayList<ParcelUpdate> updates;
    public CourierService(ArrayList<CourierAgent> agents, ArrayList<CourierParcel> parcels, ArrayList<ParcelUpdate> updates) {
        this.agents = agents;
        this.parcels = parcels;
        this.updates = updates;
    }
    public CourierAgent findAgent(String agentId) throws AgentNotFoundException {
        for (CourierAgent agent : agents) {
            if (agent.getAgentId().equals(agentId)) {
                return agent;
            }
        }
        throw new AgentNotFoundException("No courier agent found with ID: " + agentId);
    }
    public void bookParcel(CourierParcel parcel) {
        parcel.setStatus("BOOKED");
        parcels.add(parcel);
        System.out.println("Parcel booked successfully | ID: " + parcel.getParcelId() + " | Sender: " + parcel.getSenderName() + " | Receiver: " + parcel.getReceiverName());
    }
    public CourierParcel findParcel(String parcelId) throws ParcelNotFoundException {
        for (CourierParcel parcel : parcels) {
            if (parcel.getParcelId().equals(parcelId)) {
                return parcel;
            }
        }
        throw new ParcelNotFoundException("No parcel found with ID: " + parcelId);
    }
    public void assignParcelToAgent(String parcelId, String agentId) throws AgentNotFoundException, ParcelNotFoundException {
        CourierAgent agent = findAgent(agentId);
        if (!agent.isActive()) {
            throw new AgentNotFoundException("Agent " + agentId + " is currently inactive and cannot be assigned parcels.");
        }
        CourierParcel parcel = findParcel(parcelId);
        parcel.setAgentId(agent.getAgentId());
        System.out.println("Parcel " + parcelId + " successfully assigned to agent " + agent.getName() + " [" + agent.getAgentId() + "]");
    }
    public void updateParcelStatus(String parcelId, String newStatus) throws ParcelNotFoundException {
        CourierParcel parcel = findParcel(parcelId);
        String previousStatus = parcel.getStatus();
        parcel.setStatus(newStatus);
        System.out.println("Parcel " + parcelId + " status updated: " + previousStatus + " -> " + newStatus);
    }
    public void addParcelUpdate(String parcelId, String date, String notes) throws ParcelNotFoundException, ParcelOperationException {
        if (notes == null || notes.trim().isEmpty()) {
            throw new ParcelOperationException("Tracking update notes must not be empty for parcel: " + parcelId);
        }
        findParcel(parcelId);
        String updateId = "UPD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        updates.add(new ParcelUpdate(updateId, parcelId, date, notes.trim()));
        System.out.println("Tracking update [" + updateId + "] recorded for parcel " + parcelId + " on " + date);
    }
    public ArrayList<ParcelUpdate> getParcelHistory(String parcelId) throws ParcelNotFoundException {
        findParcel(parcelId);
        ArrayList<ParcelUpdate> history = new ArrayList<>();
        for (ParcelUpdate update : updates) {
            if (update.getParcelId().equals(parcelId)) {
                history.add(update);
            }
        }
        return history;
    }
    public void cancelParcel(String parcelId) throws ParcelNotFoundException {
        CourierParcel parcel = findParcel(parcelId);
        parcels.remove(parcel);
        updates.removeIf(update -> update.getParcelId().equals(parcelId));
        System.out.println("Parcel " + parcelId + " has been cancelled and all associated tracking records removed.");
    }
    public void displayAgentParcels(String agentId) {
        String agentLabel = agentId;
        for (CourierAgent agent : agents) {
            if (agent.getAgentId().equals(agentId)) {
                agentLabel = agent.getName() + " [" + agentId + "]";
                break;
            }
        }
        System.out.println("Parcels assigned to: " + agentLabel);
        boolean found = false;
        for (CourierParcel parcel : parcels) {
            if (agentId.equals(parcel.getAgentId())) {
                System.out.println("  -> Parcel ID: " + parcel.getParcelId() + " | Sender: " + parcel.getSenderName() + " | Receiver: " + parcel.getReceiverName() + " | Status: " + parcel.getStatus());
                found = true;
            }
        }
        if (!found) {
            System.out.println("  No parcels currently assigned to this agent.");
        }
    }
    public void displayAllParcels() {
        if (parcels.isEmpty()) {
            System.out.println("No parcels are currently registered in the system.");
            return;
        }
        System.out.println("Total Parcels: " + parcels.size());
        for (CourierParcel parcel : parcels) {
            String assignedAgent = (parcel.getAgentId() != null) ? parcel.getAgentId() : "Unassigned";
            System.out.println("  Parcel ID: " + parcel.getParcelId() + " | Sender: " + parcel.getSenderName() + " | Receiver: " + parcel.getReceiverName() + " | Agent: " + assignedAgent + " | Status: " + parcel.getStatus());
        }
    }
}
