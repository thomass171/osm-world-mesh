package de.yard.threed.osm2scenery.modules;

import de.yard.threed.osm2graph.osm.JtsUtil;
import de.yard.threed.osm2graph.osm.SceneryProjection;
import de.yard.threed.osm2scenery.MeshServiceFacade;
import de.yard.threed.osm2scenery.OSMToSceneryDataConverter;
import de.yard.threed.osm2scenery.SceneryObjectList;
import de.yard.threed.osm2scenery.modules.common.WayModule;
import de.yard.threed.osm2scenery.polygon20.MeshInconsistencyException;
import de.yard.threed.osm2scenery.scenery.OsmProcessException;
import de.yard.threed.osm2scenery.scenery.SceneryObject;
import de.yard.threed.osm2scenery.scenery.ScenerySupplementAreaObject;
import de.yard.threed.osm2scenery.scenery.TerrainMesh;
import de.yard.threed.osm2scenery.util.SvgWriter;
import de.yard.threed.osm2scenery.util.TagFilter;
import de.yard.threed.osm2scenery.util.TagMap;
import de.yard.threed.osm2world.Config;
import de.yard.threed.osm2world.MapData;
import de.yard.threed.osm2world.MapWay;
import de.yard.threed.osm2world.MapWaySegment2;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Created on 11.07.18.
 */
@Slf4j
@AllArgsConstructor
public abstract class SceneryModule {
    public MeshServiceFacade meshServiceFacade;
    public SceneryProjection projection;
    public String meshName;

    public static List<? extends SceneryModule> getRelevant(List<? extends SceneryModule> worldModules, MapWay mapWay) {
        return new ArrayList<>(worldModules);
    }

    /**
     * Deprecated in favor of applyTo(MapWay mapWay, TerrainMesh terrainMesh)
     */
    @Deprecated
    public abstract SceneryObjectList applyTo(MapData mapData);

    /**
     * Default implementation.
     * 1.5.24: By 2024 design SceneryContext is still used as a container for higl level terrainmesh wrapper.
     * 19.11.26: Gets the MapData the way belongs to instead of the SceneryContext, which is a singleton and
     * thus cannot reflect different inputs.
     *
     * 7.9.26: Returns true when way was processed, false when not.
     */
    public boolean applyTo(MapWay mapWay, MapData mapData) throws MeshInconsistencyException {
        //return new SceneryObjectList();
        return false;
    }

    protected String getSubConfig(String subproperty) {
        String classname = getClass().getSimpleName();
        String conf = Config.getCurrentConfiguration().getString("modules." + classname + "." + subproperty);
        return conf;
    }

    public TagFilter getTagFilter(String subproperty) {
        String filter = getSubConfig(subproperty);
        return new TagFilter(filter);
    }

    public TagMap getTagMap(String subproperty) {
        String raw = getSubConfig(subproperty);
        if (raw == null) {
            return null;
        }
        String[] elements = raw.split(",");
        TagMap tagMap = new TagMap();
        for (String s : elements) {
            String[] parts = s.split("->");
            tagMap.put(new TagFilter(parts[0]), parts[1]);
        }
        return tagMap;
    }

    /**
     * Module keonen das Default Background Material umdefinieren.
     * 21.5.19: Das ist nicht hilfreich
     * @return
     */
    /*public Material getBackgroundMaterial(){
        return null;
    }*/

    /**
     * Eine halbwegs schlüssige Klassifizierung (z.B. Garage) der Objekte geht erst, wenn der Kontext bekannt ist.
     *
     * @param mapData
     */
    public void classify(MapData mapData) throws MeshInconsistencyException {
        //default, nothing to do
    }


    public void extendMapData(String osmDatasetName, MapData mapData, OSMToSceneryDataConverter converter) {
        //default, nothing to do
    }

    /**
     * Eg.: Garage approach, Taxiwayarea, BridgeGap, Ramps.
     * 8.12.26 Should be called after the TX for creating the main way, so the way perists event though
     * a supplement failed.
     */
    public /*List<ScenerySupplementAreaObject>*/void  createSupplements(MapWay mapway) throws MeshInconsistencyException {
        //return null;
    }
}
