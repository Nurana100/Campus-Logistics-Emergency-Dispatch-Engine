package system;

import model.Request;

public class SubmitRequestCommand implements Command {

    private RequestQueue queue;
    private Request request;

    public SubmitRequestCommand(RequestQueue queue, Request request) {
        this.queue = queue;
        this.request = request;
    }

    public void execute() {
        queue.submit(request);
    }

    public void undo() {
        int n = queue.size();
        for (int i = 0; i < n; i++) {
            Request r = queue.next();
            if (r != request) {
                queue.submit(r);
            }
        }
    }

    public String describe() {
        return "Submit request " + request.getId();
    }
}
