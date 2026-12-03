package Business.WorkQueue;

import java.util.ArrayList;

public class WorkQueue {

    private final ArrayList<WorkRequest> requests = new ArrayList<>();

    /** Adds a request once; the same object may be added from several places. */
    public void add(WorkRequest request) {
        if (!requests.contains(request)) requests.add(request);
    }

    public boolean remove(WorkRequest request) { return requests.remove(request); }

    public ArrayList<WorkRequest> getWorkRequests() { return requests; }

    /** Requests in one status, for the queue filters in each work area. */
    public ArrayList<WorkRequest> filterByStatus(RequestStatus status) {
        ArrayList<WorkRequest> result = new ArrayList<>();
        for (WorkRequest r : requests) if (r.getStatus() == status) result.add(r);
        return result;
    }
}
