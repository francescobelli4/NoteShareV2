package app.models.moderationmodel;

import app.entities.ReportedListingEntity;
import app.entities.UserEntity;
import app.models.Model;
import app.utils.ListenerHelper;
import app.utils.Subscription;

import java.util.ArrayList;
import java.util.List;

public class ModerationModel implements Model {

    private final List<UserEntity> users = new ArrayList<>();
    private final List<ReportedListingEntity> reportedListings = new ArrayList<>();

    private final ListenerHelper<ModerationModelListener> listeners = new ListenerHelper<>();

    public Subscription addListener(ModerationModelListener listener) {
        return listeners.subscribe(listener);
    }

    public void setUsers(List<UserEntity> newUsers) {
        users.clear();
        users.addAll(newUsers);

        listeners.triggerEvent(listener -> listener.usersUpdated(List.copyOf(newUsers)));
    }

    public void setReportedListing(List<ReportedListingEntity> newReportedListings) {
        reportedListings.clear();
        reportedListings.addAll(newReportedListings);

        listeners.triggerEvent(listener -> listener.reportedListingsUpdated(List.copyOf(newReportedListings)));
    }

    public List<UserEntity> getUsers() {
        return users;
    }

    public List<ReportedListingEntity> getReportedListings() {
        return reportedListings;
    }

    @Override
    public void reset() {
        setUsers(new ArrayList<>());
        setReportedListing(new ArrayList<>());
    }
}
