package de.yard.threed.osm2mesh.testutils;

public class ExpectedBridge {
    public Long osmId;
    public boolean withRamps;
    public long[] approachOsmIds;

    /**
     *
     */
    public ExpectedBridge(Long osmId, long[] approachOsmIds, boolean withRamps) {
        this.osmId = osmId;
        this.withRamps = withRamps;
        this.approachOsmIds = approachOsmIds;
    }
}
