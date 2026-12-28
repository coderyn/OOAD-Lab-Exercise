package com.ooadlabexercise.control;

import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.Person;

public class SessionController {
    private String currentUserId;
    private String currentRole;
    
    //selects a sample user account and returns their role
    public String selectSampleAccount (String userId) {
        Person user = DataStore.getInstance().findUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        this.currentUserId = user.getUserId();
        this.currentRole = user.getRole();
        return currentRole;
    }

    public String getCurrentUserId() {
        return currentUserId;
    }

    public String getCurrentRole() {
        return currentRole;
    }

    //clears the current session when returning to RoleSelectionView
    public void clearSession() {
        this.currentUserId = null;
        this.currentRole = null;
    }
}
