package ms.wiwi.examarchive.ai;

import ms.wiwi.examarchive.model.User;

import java.util.concurrent.atomic.AtomicInteger;

public final class ExamAIJob {
    private final String id;
    private final String moduleid;
    private volatile String errorMessage;
    private final User user;
    private volatile ExamAIStatus status;
    private int taskCount;
    private final AtomicInteger doneTaskCount = new AtomicInteger(0);
    private boolean notification;
    public ExamAIJob(String id, String moduleID, ExamAIStatus status, User user) {
        this.id = id;
        this.status = status;
        this.moduleid = moduleID;
        this.user = user;
        this.notification = false;
    }

    public boolean wantsNotification() {
        return notification;
    }

    public void enableNotification() {
        notification = true;
    }

    public String id() {
        return id;
    }

    public User user() {
        return user;
    }

    public String moduleid() {
        return moduleid;
    }

    public ExamAIStatus status() {
        return status;
    }

    public String errorMessage() {
        return errorMessage;
    }

    /**
     * Updates the job status unless it has already reached a terminal state.
     *
     * @return whether the status was updated
     */
    public synchronized boolean updateStatus(ExamAIStatus status, String errorMessage) {
        if (this.status == ExamAIStatus.DONE || this.status == ExamAIStatus.FAILED) {
            return false;
        }
        this.status = status;
        if (errorMessage != null) {
            this.errorMessage = errorMessage;
        }
        return true;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(int taskCount) {
        this.taskCount = taskCount;
    }

    public int getDoneTaskCount() {
        return doneTaskCount.get();
    }

    public void increateDoneTaskCount(){
        doneTaskCount.incrementAndGet();
    }
}
