package system;

import model.Parcel;

public class AddParcelCommand implements Command {

    private ParcelIndex index;
    private Parcel parcel;
    private boolean applied;

    public AddParcelCommand(ParcelIndex index, Parcel parcel) {
        this.index = index;
        this.parcel = parcel;
        this.applied = false;
    }

    public void execute() {
        applied = index.add(parcel);
    }

    public void undo() {
        if (applied) {
            index.remove(parcel.getId());
            applied = false;
        }
    }

    public String describe() {
        return "Add parcel " + parcel.getId();
    }

    public boolean wasApplied() {
        return applied;
    }
}