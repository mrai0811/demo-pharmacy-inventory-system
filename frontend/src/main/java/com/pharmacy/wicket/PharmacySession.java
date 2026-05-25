package com.pharmacy.wicket;

import org.apache.wicket.protocol.http.WebSession;
import org.apache.wicket.request.Request;

public class PharmacySession extends WebSession {

    private String username;
    private String fullName;
    private String role;
    private String sessionCookie; // backend JSESSIONID

    public PharmacySession(Request request) {
        super(request);
    }

    public void signIn(String username, String fullName, String role, String sessionCookie) {
        this.username      = username;
        this.fullName      = fullName;
        this.role          = role;
        this.sessionCookie = sessionCookie;
    }

    public void signOut() {
        this.username      = null;
        this.fullName      = null;
        this.role          = null;
        this.sessionCookie = null;
        invalidate();
    }

    public boolean isSignedIn()      { return username != null; }
    public boolean isAdmin()         { return "ADMIN".equals(role); }
    public String  getUsername()     { return username; }
    public String  getFullName()     { return fullName; }
    public String  getRole()         { return role; }
    public String  getSessionCookie(){ return sessionCookie; }

    public static PharmacySession get() {
        return (PharmacySession) WebSession.get();
    }
}
