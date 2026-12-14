# osm-world-mesh
Create world scenery from OSM data. See also [Draft of a prototype](https://ubuntu-server.udehlavj1efjeuqv.myfritz.net/worldmesh/worldmesh.html).


# History
The most wrong estimation for building a world scenery from OSM data
is the assumption it is just the iterative creation of textured geometries from
OSM lines. The main challanges are:

* keeping the mesh gapless
* keeping the mesh overlap free
* keeping the mesh seamless
* use correct and visually acceptable elevations

This project started some years ago as fork of https://github.com/tordanik/OSM2World, 
which already provides a very sophisticated implementation for creating 
three-dimensional models of the world from OpenStreetMap data.

Unfortunately OSM2World is a wide range project which covers the complete
pipeline from OSM data to different renderer, thus causing many dependencies and thus
high complexity.

So the next step was to remove unneeded components (eg. some renderer)
and the introduction of GridBoundaries combined with a polygon based
approach, which finally led to separation
from the initial fork.

The steps for scenery building are
* Create polygons for all OSM areas and supplements
* Create background to fill all gaps not covered by OSM (Phase.BACKGROUND with FTR_SMARTBG enabled)
* Create decorations
* Handle overlaps of decorations(?)


However, even GridBoundaries couldn't provide a useful solution for
the "gapless mesh" requirement.

26.3.24 new gridless DB approach

There is no longer a mapnode location inside/outside grid (outside (sub)mesh will always abort)

09.02.26 Again, new approach. Still DB based, but more simple:

* Now single tiles that need to fit each other but just a global mesh.
* With polygons in DB instead of lines (its hard to derive 
polygons just from points/lines)
* No triangulation before model creation.
* Again try a mesh with background to initially avoid
holes in polygons. Gaps might be filled later by supplements. 
That means a mesh is just one background polygon initially. But even in 2026 maintaining background is really complex.
For now postponed to tile generation
* Simple configuration just by Spring
* No textures but (FG?) land classes (what about wayland?). Maybe better independent land classes with mapping to FG.
* Viewer2d (benefit file io) or browser client (benefit leaflet)
* Avoid cloned OSM data and projected coordinates in DB
* Even though needed in principle on boundaries for a FG prototype we still refrain from using traditional 'cut's because of it's possible complexity. We'll later use a 'smart cut' on polygon lines during tile export from DB.
* What is the difference between 'cut' and 'clip'? cut' only related to boundaries and 'clip' related to any polygon to make it fit. 

* Populating a blank tile in steps (order by elevation predictability desc):
  * Add water (river, lake). Maybe channel bridges. Water has fix or constant/predictable elevation
  * Add railways (incl. bridges). Railways have similar predictable elevation like water.
  * Add highways 
  * For all ways create all required connector before creating the way instead of modifying the way later.
  * smaller roads
  * buildings
  * Enhancements (if enabled)
  * Decorations (if enabled)

Latest idea for bridges is: Still don't contribute to terrain mesh, rather a volume object. And we need
to consider GraphBasedObject some day. Could use a ObjectPositioner for
positioning an external model on the mesh, exactly aligned to the mesh. The surface
of the bridge model could be covered by a texture that matches
the layout of the connected ways (lanes, sidewalk).

# Phrases/Glossar/Term definitions:

| Term | Definition |
|------|------------|
| way | everything from path to highway. A 'road' ... |
| river | everything from ... to. Rhine |
| supplement | a polygon that is not an OSM area but is needed to fill gaps or to enhance the mesh. Eg. a bridge ramp, a bridge gap, waytoareafiller etc. A supplement always is connected to an OSM related polygon. And a OSM related polygon might have several supplements |

# Refactorings
components that need a platform like 
* PortableModelList for GLTF building will
* graph for traffic graph

get a separate module. But for migration its easier to keep
tcp dependencies for a while.

# Data Model
The base item is a mesh for a tile. It has a clearly
defined outline, eg. a coastline or just some outline.
Important is that the outline defines elevation absolutly?
The outline also defines the background of a mesh. So an initial mesh
is just a background polygon.

osmNode is unique and unambiguous always. The location (LatLon) is
that of OSM and thus a fix reference.

MeshNode is the result of some mesh creation and the location is
a vague result including projection. The location isn't suited
for lookup. Lookup needs to be done by the semantics of the point.
Most meshNodes should be related to an osmNode.

# Implementation details

## Supplement candidates along a line
`SceneryMesh.createStripCandidatesAlongLine(line, left, startWidth, endWidth)` creates supplement
candidates (`MeshFillCandidate`), e.g. for the left and right area of a bridge ramp, as a strip along
a line (typically a way outline) on one side of it. It only creates the geometry, so there is one candidate
or none. Overlaps with other areas are checked later, and the candidate is not yet related to the mesh
(no `wayLine`/`targetLine`).

### Standard case
* Every point `p[i]` of the line is moved to the requested side by the width at that point. The width is
  interpolated by distance along the line from `startWidth` to `endWidth`, so a width of 0 at one end
  results in a wedge like a bridge ramp (see 'Bridge ramps').
* The direction is the normal of the adjacent segment at the line ends, and the averaged normal of both adjacent
  segments (miter join) at inner points. At sharp bends the miter is limited to 2 × width.
* The ring of the polygon is the line from start to end and back along the offset line (`p0..pn, qn..q0`).
  Offset points identical to their line point (width 0) are skipped. The polygon is always CCW.

The diagrams show the test cases of `SceneryMeshTest`. They are generated by
`docs/images/SceneryMeshTest/gen_strips.py`.

Straight line, both sides:

![Straight line](docs/images/SceneryMeshTest/strip-straight.svg)

Tapered width (wedge):

![Tapered width](docs/images/SceneryMeshTest/strip-tapered.svg)

Bend, outer and inner side (miter):

![Bend](docs/images/SceneryMeshTest/strip-bend.svg)

### Limitation: Curves tighter than the width
When a curve is tighter than the width, the offset line crosses itself or even the line. Offset points that would
make the offset line run backwards are already dropped while creating it, but that isn't sufficient e.g. for a
U-turn with 2m between both legs and a 5m wide strip (`SceneryMeshTest.testStripCandidatesTightCurve()`) the offset
line of the first leg ends up beyond the second leg and vice versa. The resulting strip is invalid and for now
there is no candidate at all. Repairing the strip (splitting it into faces and keeping those inside the strip
and on the requested side of the line) was tried, but didn't appear to be a good solution yet.

For a closed line there is no candidate either, because the strip would be a polygon with a hole.

![Tight curve](docs/images/SceneryMeshTest/strip-tight-curve.svg)

## Bridge ramps
`Bridge.createSupplements()` creates the left and right ramp (embankment) along each way approaching a bridge.
It is called via `WayModule.createSupplements()` after a way has been added (see `OsmService.processMapData()`).

* Only ways that are no bridge themselves and have a `BRIDGE_CONNECTOR` at their start or end node get ramps.
  Of the polygons of such a way only the one touching the bridge connector is used. Nodes are compared in
  projected coordinates with a tolerance of 1cm, because nodes unprojected separately differ slightly.
* The ramp lines are the left and right outline of that way polygon (`MeshPolygonHelper.getLeftLineOfWay()`/
  `getRightLineOfWay()`), starting at the bridge connector and truncated to `RAMP_LENGTH` (20m).
* Each ramp is a strip from `createStripCandidatesAlongLine()` on the outer side of the outline. It has its full
  width `BRIDGE_ELEVATION` × `RAMP_SLOPE` (7m × 1.5 = 10.5m) at the bridge connector and narrows to 0 at
  `RAMP_LENGTH`. On a shorter way it is cut off before. The bridge elevation is fixed for now, because elevation
  isn't available yet.
* Ramps are persisted like areas: Type `AREA`, clipped to existing ways and connectors
  (`SceneryAreaObject.clipToWays()`), and existing areas they overlap are adjusted. Later ways might split them.
  But they have the osmId of the approach way, so `MeshService.deletePolygon()` removes them together with the
  way when it is rebuilt. They can be told apart from the way polygon by their type (`AREA` vs. `WAY`).
* When creating a ramp fails (e.g. overlapping a building or completely covered by ways), it is recorded as
  failure of the way. The way itself is already persisted then.

Test case is `AbstractWayModuleTest.testBridge23245301InDesdorf()`: The K41 bridge over the A61 with its two
approach ways in all orders of processing.

# Modules
## osm2mesh
basic OSM utils, no SpringBoot

## Services
The main SpringBoot modules.
### POST

* osm(xml)
* airport()

### GET (might be cached)
* trafficgraph(area,cluster)
* groundnet(icaos)?
* terrain(area, materials={basic,osm2world,wood}): 
* objects(area)
* terrasync(area): compatible with TerraSync 
  object/model/terrain/STG
  and ready to be used from tcp-flightgear:TravelScene[Bluebird]

## Traditional
??

# Build
The geotools are not in maven central.

# Provider

* SRTM?
...

# Known Problems
## Connector setback exceeds a short way segment
A junction connector cuts back each attached way by a fixed setback of 5.5m
(`SceneryWayConnector.createConnectorRectangle()` -> `WayArea.shiftStartOrEnd(node, 5.5)`).
`WayArea.shift()` only moves the end pair towards its neighbour pair, without checking whether
that neighbour is closer than the setback. When the last segment of a way is shorter than 5.5m,
the shifted pair ends up behind the previous node. `WayArea.replaceEnd()`/`replaceStart()` then replaces
only the outer pair but keeps the inner one, so the way outline runs forward and back again. The resulting
self intersecting polygon fails with `MeshInconsistencyException: invalid polygon for way`.

Example: In 'Desdorf' track 477263056 (from 'bridge-K41-A61.xml') starts at node 4706442016 on the
'Karenhof' track 24879711. This makes node 4706442016 a junction, which is only 2.8m away from node 270353279
(and 3.3m from 270353280 on the other side). Processing both ways in one mesh leads to the error.

Since junctions close to another node are quite common in OSM data, a fix is needed. Options:
* `shift()` walks along the outline over several segments and `replaceStart()`/`replaceEnd()` drops pairs within the setback (most robust).
* Limit the setback to the segment length (simple, but the connector might become tiny or invalid).
* Merge nodes that are only a few meters apart in the data (a workaround rather than a fix).

# Helper
## DB queries
```
select p.osmid,p.type,pn.index,pn.meshnode_id from worldmesh_test.meshpolygon p,worldmesh_test.meshpolygonnode pn
where p.id = pn.meshpolygon_id
--and p.osmid=255563538
order by p.osmid,pn.index
```

```
select p.osmid,p.type,np.* from worldmesh_test.meshpolygon p,worldmesh_test.meshnodepair np
where p.id = np.meshpolygon_id
and p.osmid=255563538
```

```
select p.osmid,p.type,pn.* from worldmesh_test.meshpolygon p,worldmesh_test.meshpolygonnode pn, worldmesh_test.meshnode n
where p.id = pn.meshpolygon_id and pn.meshnode_id = n.id
and p.osmid=255563538
```


