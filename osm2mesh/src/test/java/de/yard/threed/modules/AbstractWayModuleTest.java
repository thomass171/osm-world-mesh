package de.yard.threed.modules;

import de.yard.threed.MeshServiceFactory;
import de.yard.threed.ValidatorServiceFactory;
import de.yard.threed.osm2mesh.testutils.DefaultMockingSceneryTest;
import de.yard.threed.osm2graph.osm.JtsUtil;
import de.yard.threed.osm2mesh.testutils.MeshTestData;
import de.yard.threed.osm2scenery.modules.Bridge;
import de.yard.threed.osm2scenery.modules.HighwayModule;
import de.yard.threed.osm2scenery.modules.common.WayModule;
import de.yard.threed.osm2scenery.polygon20.MeshPolygon;
import de.yard.threed.osm2scenery.polygon20.MeshPolygonType;
import de.yard.threed.osm2scenery.util.SvgWriter;
import de.yard.threed.osm2world.MapData;
import de.yard.threed.osm2world.MapWay;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static de.yard.threed.TestUtil.validateMeshPolygon;
import static de.yard.threed.osm2mesh.DesdorfExpectations.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public abstract class AbstractWayModuleTest extends DefaultMockingSceneryTest {

    protected abstract MeshTestData setupForDesdorf(MeshServiceFactory meshServiceFactory, ValidatorServiceFactory validatorServiceFactory) throws Exception;

    MeshTestData desdorfTestData;
    WayModule wayModule;

    @BeforeEach
    public void setUp() throws Exception {
        desdorfTestData = setupForDesdorf(getMeshServiceFactory(), getValidatorServiceFactory());
        wayModule = new HighwayModule(desdorfTestData.meshServiceFacade, desdorfTestData.gridCellBounds.getProjection(), "Desdorf");
    }

    @Test
    public void testWay24879711() throws Exception {

        MapWay way = desdorfTestData.fullMapData.findMapWay(24879711);

        wayModule.applyTo(way, desdorfTestData.fullMapData);

        SvgWriter.build()
                .addMeshPolygons(desdorfTestData.meshServiceFacade.loadMesh("Desdorf").polygons, desdorfTestData.getGridCellBounds().getProjection())
                .writeTmpFile();
    }

    @Test
    public void testWay107468171() throws Exception {

        MapWay way = desdorfTestData.fullMapData.findMapWay(107468171);

        wayModule.applyTo(way, desdorfTestData.fullMapData);

        SvgWriter.build()
                .addMeshPolygons(desdorfTestData.meshServiceFacade.loadMesh("Desdorf").polygons, desdorfTestData.getGridCellBounds().getProjection())
                .writeTmpFile();
    }

    @Test
    public void testDesdorfLowerK41() throws Exception {

        MapWay way = desdorfTestData.fullMapData.findMapWay(24927839);

        wayModule.applyTo(way, desdorfTestData.fullMapData);
    }

    @Test
    public void testDesdorfUpperK41() throws Exception {

        MapWay way = desdorfTestData.fullMapData.findMapWay(182152619);
        double width = 7.7;

        wayModule.applyTo(way, desdorfTestData.fullMapData);

        /*assertEquals(255563538, firstSegment.getStartConnector().getOsmId());
        assertEquals(SceneryWayObject.WayOuterMode.CONNECTOR, firstSegment.getStartMode());

        assertNotNull(firstSegment.getEndConnector());
        assertEquals(SceneryWayObject.WayOuterMode.CONNECTOR, firstSegment.getEndMode());
        wayModule.applyTo(way, desdorfTestData.fullMapData);
*/

       /* assertEquals(251517906/*correct??* /, lastSegment.getStartConnector().getOsmId());
        assertEquals(SceneryWayObject.WayOuterMode.CONNECTOR, lastSegment.getStartMode());

        assertNull(lastSegment.getEndConnector());
        assertEquals(SceneryWayObject.WayOuterMode.DEADEND/*why not boundary?? 18.3.26 we have no cut, so why not connector?* /, lastSegment.getEndMode());
*/
        SvgWriter.build(/*desdorfTestData.gridCellBounds*/)
                // terrainMesh not populated
                .addMeshPolygons(desdorfTestData.terrainMesh.polygons, desdorfTestData.getGridCellBounds().getProjection())
                .writeTmpFile();
    }

    /**
     * The small paths 33817500 and 33817501 are connected at node 387409895
     */
    @Test
    public void testSimpleMainConnectionInDesdorf() throws Exception {

        MapWay way33817500 = desdorfTestData.fullMapData.findMapWay(33817500);
        MapWay way33817501 = desdorfTestData.fullMapData.findMapWay(33817501);

        wayModule.applyTo(way33817500, desdorfTestData.fullMapData);

        MeshPolygon meshWayConnector = desdorfTestData.meshServiceFacade.getPolygons(387409895).get(0);
        validateMeshPolygon(expectedConnector387409895, meshWayConnector);

        //SVG not possible?
        SvgWriter.build()
                // terrainMesh not populated
                .addMeshPolygons(desdorfTestData.terrainMesh.polygons, desdorfTestData.getGridCellBounds().getProjection())
                .writeTmpFile();
    }

    /**
     * 107468169 had bad polygon once
     */
    @Test
    public void testConnector445410497InDesdorf() throws Exception {

        MapWay way107468169 = desdorfTestData.fullMapData.findMapWay(107468169);

        wayModule.applyTo(way107468169, desdorfTestData.fullMapData);

        MeshPolygon meshWayConnector = desdorfTestData.meshServiceFacade.getPolygons(445410497).get(0);
        validateMeshPolygon(expectedConnector445410497, meshWayConnector);

        SvgWriter.build()
                .addMeshPolygons(desdorfTestData.meshServiceFacade.loadMesh("Desdorf").polygons, desdorfTestData.getGridCellBounds().getProjection())
                .writeTmpFile();

    }

    /**
     * All orders of adding the ways of the K41 bridge: north K41 23245302, bridge 23245301, south K41 182152619.
     */
    static Stream<List<Long>> bridge23245301InvolvedWays() {
        return Stream.of(
                List.of(23245302L, 23245301L, 182152619L),
                List.of(23245302L, 182152619L, 23245301L),
                List.of(23245301L, 23245302L, 182152619L),
                List.of(23245301L, 182152619L, 23245302L),
                List.of(182152619L, 23245302L, 23245301L),
                List.of(182152619L, 23245301L, 23245302L));
    }

    /**
     * K41 bridge 23245301 over the A61 (from 'Desdorf/bridge-K41-A61.xml') with the K41 ways at both ends.
     * The order of adding the ways shouldn't affect the result.
     */
    @ParameterizedTest(name = "way order {0}")
    @MethodSource("bridge23245301InvolvedWays")
    public void testBridge23245301InDesdorf(List<Long> involvedWays) throws Exception {

        MapData mapData = desdorfTestData.getMapData(MeshTestData.DESDORF_BRIDGE_K41_A61);
        for (long wayOsmId : involvedWays) {
            // like OsmService does
            wayModule.applyTo(mapData.findMapWay(wayOsmId), mapData);
            wayModule.createSupplements(mapData.findMapWay(wayOsmId));
        }

        // The bridge has only two nodes. At both a K41 way connects (182152619 at the start, 23245302 at the end).
        for (long nodeOsmId : new long[]{251517908, 251517909}) {
            MeshPolygon connector = desdorfTestData.meshServiceFacade.getPolygons(nodeOsmId).get(0);
            assertNotNull(connector, "connector " + nodeOsmId);
            assertEquals(MeshPolygonType.BRIDGE_CONNECTOR, connector.getType(), "connector type " + nodeOsmId);
        }

        MeshPolygon southConnector = desdorfTestData.meshServiceFacade.getPolygons(251517908).get(0);
        validateMeshPolygon(expectedConnector251517908, southConnector);

        // Left and right ramp at both K41 ways. None for the bridge itself.
        // The ways are straight for more than RAMP_LENGTH, so each ramp is a triangle RAMP_LENGTH long and
        // BRIDGE_ELEVATION * RAMP_SLOPE wide.
        double expectedRampArea = Bridge.RAMP_LENGTH * Bridge.BRIDGE_ELEVATION * Bridge.RAMP_SLOPE / 2;
        for (long wayOsmId : new long[]{182152619, 23245302}) {
            // ramps are areas with the osmId of the way
            List<MeshPolygon> ramps = getPolygonsOfType(wayOsmId, MeshPolygonType.AREA);
            assertEquals(2, ramps.size(), "ramps of " + wayOsmId);
            for (MeshPolygon ramp : ramps) {
                assertEquals(expectedRampArea, JtsUtil.project(ramp.getGeoPolygon(), desdorfTestData.getGridCellBounds().getProjection()).getArea(), 0.1, "area of ramp of " + wayOsmId);
            }
        }
        assertEquals(0, getPolygonsOfType(23245301, MeshPolygonType.AREA).size(), "ramps of bridge");
        // no overlaps
        assertNull(desdorfTestData.meshServiceFacade.loadMesh("Desdorf").isValid(), "mesh valid");

        SvgWriter.build()
                .addMeshPolygons(desdorfTestData.meshServiceFacade.loadMesh("Desdorf").polygons, desdorfTestData.getGridCellBounds().getProjection())
                .writeTmpFile();

    }

    private List<MeshPolygon> getPolygonsOfType(long osmId, MeshPolygonType type) {
        return desdorfTestData.meshServiceFacade.getPolygons(osmId).stream()
                .filter(p -> p.getType() == type).map(p -> (MeshPolygon) p).toList();
    }
}
