package system;

public class BlockRoadCommand implements Command {

    private Router router;
    private int fromId;
    private int toId;
    private boolean applied;

    public BlockRoadCommand(Router router, int fromId, int toId) {
        this.router = router;
        this.fromId = fromId;
        this.toId = toId;
        this.applied = false;
    }

    public void execute() {
        boolean alreadyBlocked = router.getGraph().isBlocked(fromId, toId);
        applied = !alreadyBlocked && router.blockRoad(fromId, toId);
    }

    public void undo() {
        if (applied) {
            router.unblockRoad(fromId, toId);
            applied = false;
        }
    }

    public String describe() {
        return "Block road " + fromId + "-" + toId;
    }

    public boolean wasApplied() {
        return applied;
    }
}
