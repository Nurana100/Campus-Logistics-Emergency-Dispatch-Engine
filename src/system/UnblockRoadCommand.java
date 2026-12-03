package system;

public class UnblockRoadCommand implements Command {

    private Router router;
    private int fromId;
    private int toId;
    private boolean applied;

    public UnblockRoadCommand(Router router, int fromId, int toId) {
        this.router = router;
        this.fromId = fromId;
        this.toId = toId;
        this.applied = false;
    }

    public void execute() {
        boolean isBlocked = router.getGraph().isBlocked(fromId, toId);
        applied = isBlocked && router.unblockRoad(fromId, toId);
    }

    public void undo() {
        if (applied) {
            router.blockRoad(fromId, toId);
            applied = false;
        }
    }

    public String describe() {
        return "Unblock road " + fromId + "-" + toId;
    }

    public boolean wasApplied() {
        return applied;
    }
}
