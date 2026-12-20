package app.network;

import dtos.OnBalanceUpdatedEventDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsersManagerTest {

    private UsersManager usersManager;

    @BeforeEach
    void setUp() {
        usersManager = new UsersManager();
    }

    @Test
    void addLoggedInUser() {
        NetworkUser mockedNetworkUser = mock(NetworkUser.class);
        usersManager.addLoggedInUser("testUsername", mockedNetworkUser);
        assertEquals(mockedNetworkUser, usersManager.getLoggedInUser("testUsername"));
    }

    @Test
    void removeLoggedInUser() {
        NetworkUser mockedNetworkUser = mock(NetworkUser.class);
        usersManager.addLoggedInUser("testUsername", mockedNetworkUser);
        usersManager.removeLoggedInUser("testUsername", mockedNetworkUser);
        assertNull(usersManager.getLoggedInUser("testUsername"));
    }

    @Test
    void notifyUser() {

        NetworkUser mockedNetworkUser = mock(NetworkUser.class);
        usersManager.addLoggedInUser("testUsername", mockedNetworkUser);

        usersManager.notifyUser("testUsername", new OnBalanceUpdatedEventDTO(1, true));
        verify(mockedNetworkUser).addOutMessage(any());
    }

    @Test
    void notifyUser_NotFound() {

        NetworkUser mockedNetworkUser = mock(NetworkUser.class);

        usersManager.notifyUser("testUsername", new OnBalanceUpdatedEventDTO(1, true));
        verify(mockedNetworkUser, times(0)).addOutMessage(any());
    }
}