package com.finpro.frontend.tournament;

public record Round(int stage, String stageName, int leg, int legs, boolean homeVenue) {

    public String getName() {
        return legs > 1 ? stageName + " - Leg " + leg : stageName;
    }

    public boolean isDeciding() { return leg == legs; }

    public String getVenueLabel() { return homeVenue ? "Kandang" : "Tandang"; }
}
