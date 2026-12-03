package system;

import model.Incident;

public class ReportIncidentCommand implements Command {

    private EmergencyDispatcher dispatcher;
    private Incident incident;

    public ReportIncidentCommand(EmergencyDispatcher dispatcher, Incident incident) {
        this.dispatcher = dispatcher;
        this.incident = incident;
    }

    public void execute() {
        dispatcher.report(incident);
    }

    public void undo() {
        int n = dispatcher.size();
        Incident[] keep = new Incident[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            Incident other = dispatcher.dispatchNext();
            if (other != incident) {
                keep[count] = other;
                count++;
            }
        }
        for (int i = 0; i < count; i++) {
            dispatcher.report(keep[i]);
        }
    }

    public String describe() {
        return "Report incident " + incident.getId();
    }
}
