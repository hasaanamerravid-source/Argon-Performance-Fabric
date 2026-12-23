# Changelog

## 0.6.0

New version for Minecraft 26.4.1. Structure layout and seeds are still unchanged from vanilla. Every
mixin target class is byte-identical between 26.4 and 26.4.1, so the 26.4 mixins apply without
changes; the release adds runtime switches, a new layout counter, and an integer-only octree query.

### Switches

- New `ArgonOptions`: two JVM system properties read once at startup.
  `-Dargon.layout=false` hands every layout call back to vanilla (`JigsawBlock.canAttach`, both
  `Shapes.create` wraps, the seed join, and the Placer overlap/record wraps all fall through).
  `-Dargon.frameCadence=false` leaves the frame limiter alone and keeps the F3 pacing state off.
  Both default to on, whitespace and case are ignored, and an unrecognised value keeps the default
  instead of switching a feature off.
- The F3 line appends `layout off` or `cadence off` while a switch is off, so a run with a switch
  cannot be mistaken for a normal one.
- The startup log warns which switch is off, naming the property to remove.

### Telemetry

- `ArgonProfiler.LAYOUTS` counts jigsaw structure starts whose free region was carried by the
  octree, bumped once per structure seed in `JigsawPlacementMixin`. It is part of `Snapshot` as
  `layouts()`, cleared by `reset()`, and shown in F3 as `<n>l` after the piece counts.

### Performance

- `BoxOctree.hasRoomFor` no longer touches doubles. The deflated-region containment test (six
  additions and six double comparisons per candidate) is folded once in the constructor into six
  integer thresholds, each settled against the exact predicate so an ulp of rounding at an integer
  boundary cannot flip a candidate, with saturation at the int range. The whole candidate query now
  runs in integer registers. A new differential test checks the thresholds against the original
  double predicate on random fractional region bounds, and it is the test that caught the rounding
  case in the first place.

### Tests

- Added `ArgonOptionsTest`: default, recognised spellings, and typo fallback.
- `ArgonProfilerTest` covers the new `layouts` counter and its reset.
- `BoxOctreeTest` gains `fractionalRegionContainmentMatchesDoubles`.

### Build

- Version is `0.6.0`. The installed jar is `argon-0.6.0.jar`, and the F3 brand line reports
  `0.6.0+26.4.1`. Targets Minecraft 26.4.1 on Java 25.
- Fabric Loom is `1.20.2` (requires Gradle 9.9 or newer), Fabric Loader is `0.20.1`,
  JUnit is `6.1.3`, and the Gradle wrapper is `9.9.4`.
- `fabric.mod.json` requires `fabricloader >=0.20.1` and `minecraft ~26.4.1`.

## 0.5.0

New version for Minecraft 26.4. Structure layout and seeds are unchanged from vanilla. This
release ports the debug line to 26.4's debug-entry system and re-checks every mixin target
against the 26.4 bytecode.

### 26.4

- Jigsaw targets still resolve in 26.4. The seed path still builds two `Shapes.create` shapes and
  joins them with `ONLY_FIRST`, and the Placer still builds three shapes around one
  `joinIsNotEmpty` and one `joinUnoptimized`. The captured locals `aabb`, `box`, and `targetBB`
  still each name exactly one variable.
- 26.4 adds corner constraints to jigsaw pieces. A candidate rejected by its `CornerConstraint`
  is rejected between the overlap test and the piece record, so the octree still records only
  the pieces vanilla places.
- `FramerateLimiter.limitDisplayFPS` keeps the same logic in 26.4, so frame cadence is
  unchanged. The 260 cut-off is still vanilla's unlimited cut-off.
- The debug line moved from `DebugScreenOverlay.extractLines`, which 26.4 removed, to a tail
  inject on `DebugEntryVersion.display` in the new debug-entry system. The line still uses the
  priority block and still reads the live frame limit.
- The per-batch brand-line de-duplication is gone with the old extract path: 26.4 renders each
  enabled entry once per frame. The text cache keyed on the layout counters stays.

### Build

- Version is `0.5.0`. The installed jar is `argon-0.5.0.jar`, and the debug line reports
  `0.5.0+26.4`. Targets Minecraft 26.4 on Java 25.
- Loom is `1.19.7`. Loom 1.18.2 fails on 26.4 while parsing the year-based version string in its
  LWJGL library processor.

## 0.4.0

New version for Minecraft 26.3. No change to vanilla output: structure layout, seeds, and frame
pacing produce the same result as before; everything added is opt-in telemetry, pure logic, and a
single shared implementation across loaders.

### Sync

The Fabric and NeoForge builds now ship the same shared sources. Previously small differences
existed for no reason; both loaders carry identical `argon.*` code, mixins, `argon.mixins.json`,
and tests, differing only in the loader entry point, `LoaderNames`, and the loader metadata.

### Profiling

- `ArgonProfiler` gains two counters alongside `PIECES_TESTED` and `OCTREE_CHECKS_SAVED`:
  `SHAPES_DEFERRED` (vanilla `Shapes.create` calls Argon did not build) and `SHAPES_RESOLVED`
  (deferred shapes that had to be built anyway for a vanilla fall-through). Both are `LongAdder`s
  for the multi-threaded worldgen path.
- `ArgonProfiler.snapshot()` returns an immutable `Snapshot` of every counter.
- The F3 line appends `<deferred>d <resolved>r` next to the existing `<tested>p <saved>o` counts
  when any jigsaw work has happened.

### Frame Cadence

- `FrameCadence.releasedFrames()` and `lateFrames()` report paced-frame counts since construction
  or the last `resetStatistics()`.
- `FrameCadence.resetStatistics()` clears those counts without touching the pacing clock. Pacing
  behaviour itself is unchanged.

### Low-level helpers

- `argon.util.Arithmetic` adds `saturatedAdd`/`saturatedSubtract` (int and long, no wrapping),
  full-range `long` `order`, `clamp`, `floorDiv`, `ceilDiv`, `floorMod`, matching `Math` semantics
  on the integer edges.
- New `argon.util.ChunkMath`: pure section/chunk coordinate math (`blockToSection`, `sectionToBlock`,
  `blockInSection`, `blockToChunk`, `chunkToBlock`, `chunkKey`, `chunkX`, `chunkZ`) with negative
  coordinates rounding toward negative infinity and no game state.
- The synchronized `JigsawMatch` attach rule, `BoxOctree`, `DeferredShape`, and `TrojanVoxelShape`
  are unchanged; the cross-product parity test against `JigsawBlock.canAttach` now runs on both
  loaders.

### Build

- Version is `0.4.0`. The installed jar is `argon-0.4.0.jar`, and the F3 brand line reports
  `0.4.0+26.3`. Targets Minecraft 26.3 on Java 25.

## 0.3.2

Maintenance release. No behavioral changes to layout or frame cadence; rebuilt against the current toolchain and dependency set.

### Build

- Version is `0.3.2`. The installed jar is `argon-0.3.2.jar`, and the F3 brand line reports `0.3.2+26.3`.

## 0.3.1

Structure layout and seeds are unchanged. This version removes the remaining vanilla shape work from the candidate path, halves the octree leaf footprint, and trims the frame clock.

### Layout

- The region shape, a piece's local free shape, and both candidate shapes are now deferred. `DeferredShape` carries the box and builds `Shapes.create(box)` only if a call reaches vanilla. Argon's own test and record wraps answer from the octree, so a candidate no longer allocates an `ArrayVoxelShape` and its three coordinate lists just to have them discarded. The seed's two shapes are deferred the same way.
- `BoxOctree` leaves hold six ints per box with an inclusive maximum instead of six doubles with a widened half-open maximum. This halves the leaf array and removes the int-to-double conversion on insert and the deflated doubles on the leaf scan. The 0.25 deflate is the inclusive cell test for integer boxes, so the hot query compares the candidate's `BoundingBox` ints directly. A piece at `Integer.MAX_VALUE` still fits without widening, and the coordinate-limit test still covers it.
- A node subdivides when the leaf is full rather than one insertion later, so the 32-box array that used to be copied and then discarded is never allocated.
- The child array is sized to the axes that actually split (two, four, or eight slots) instead of always eight.
- `intersectsAnyBox` stays a half-open query for fractional callers and tests, but it is no longer on the layout path.

### Frame Cadence

- The cached interval is rounded to the nearest nanosecond instead of truncated.
- `waitUntil` returns the clock reading that showed the deadline, and the jitter estimate uses it, so a paced frame reads the clock one fewer time.

### Build

- Version is `0.3.1`. The installed jar is `argon-0.3.1.jar`, and the F3 brand line reports `0.3.1+26.3`.

### Tests

- Added `DeferredShapeTest`, which checks the carrier against `Shapes.create` for a world-space box and for a box inside the unit cube, including the memoised resolution.
- Added a fractional half-open probe test against the new integer leaf storage, and extended the coordinate-limit test to the half-open query at `Integer.MAX_VALUE`.
- The mixin injection test now covers the two seed and three Placer `Shapes.create` call sites as well.

## 0.3.0

Structure layout and seeds are unchanged. This version is edge-case correctness, thin-region layout performance, and improvements in reliability.

### Layout

- `BoxOctree` widens a `BoundingBox` before adding one to its maximum coordinates. At `Integer.MAX_VALUE` the old int addition wrapped negative, so a piece at the positive coordinate limit was silently left out of the tree and an overlapping candidate was accepted. The 0.25-deflated query box uses the same widening.
- A node now subdivides along whichever axes are at least two blocks wide instead of refusing to split unless all three were. A flat or rod-shaped structure region used to keep every piece in one leaf and scan them linearly.
- The root starts at depth zero, so `MAXIMUM_DEPTH = 5` now allows five subdivision levels instead of four.
- The active child count is sized to the number of axes that actually split, up to eight, so a one- or two-axis split does not walk empty child slots.
- Removed the unused `ArgonProfiler.TOTAL_LAYOUT_TIME_NS` counter.

### Frame Cadence

- `FrameCadence.waitUntil` clears the thread's interrupt flag while it parks and restores it before returning. `LockSupport.parkNanos` returns immediately while the flag is set, so an interrupted render thread used to busy-spin through the park window; the interrupt is still delivered after the wait.

### Jigsaw

- The centre-piece capture in `JigsawPlacementMixin` is keyed on the local name `box` instead of being the first `BoundingBox` argument. The named form is the local the target actually uses and does not depend on argument order.

### Debug

- `TrojanVoxelShape.getCoords` now returns the coordinates of its filled 1x1x1 placeholder. It used to return an empty list for a non-empty discrete shape, so any accidental vanilla shape query on the carrier would index an empty coordinate list instead of seeing a small valid shape.

### Build

- The wrapper waits up to 60 seconds for the distribution download and retries three times with a one-second backoff. The previous 10-second timeout and zero retries made a slow connection fail before the build started.
- Version is `0.3.0`. The installed jar is `argon-0.3.0.jar`, and the F3 brand line reports `0.3.0+26.3`.

### Tests

- Added a differential test that compares `BoxOctree.hasRoomFor` with the real vanilla `Shapes.join` and `Shapes.joinIsNotEmpty` free-space algebra, candidate for candidate.
- Added regression tests for a piece at `Integer.MAX_VALUE`, for subdivision of a region one block wide on an axis, for the carrier's placeholder coordinates, and for interrupt preservation in frame pacing.

## 0.2.4

Every layout change in this entry was checked against the vanilla source of `JigsawPlacement`, `JigsawBlock`, `BooleanOp`, and `Shapes`, and the octree is verified candidate-for-candidate against vanilla's own free-space algebra.

- `JigsawBlock.canAttach` now keeps vanilla's `target.name() == null` guard. A null child name means the connector matches anything. Vanilla templates never produce one because `JigsawBlockInfo.parse` defaults the name, but a mod that builds a `JigsawBlockInfo` directly does, and the name-first matcher used to reject those.
- Removed the rigid-child skip. It skipped a child when the parent connector faced outside the structure box or into a placed piece, on the claim that vanilla would reject it. The connector is only recorded when it sits inside the parent piece, and the parent piece is already in the octree, so the guard was true for every recorded connector and it dropped rigid children that vanilla places. Those candidates run vanilla now.
- Removed the tried-element identity list. In 26.3 the wrapped `Lists.newArrayList` is the candidate piece list, which is iterated but never `contains`-checked, so the identity map was written on every add and read never. Deduplicating it was rejected because dropping a repeated candidate changes which pieces are tried and therefore the random sequence.
- The octree query is named for the answer it gives. `hasRoomFor` is the accept case, and the overlap wrap stands in for the reject side of `joinIsNotEmpty`, so both agree with vanilla's `!joinIsNotEmpty(free, deflated, ONLY_SECOND)`.
- `JigsawPlacement$Placer.tryPlacingChildren` takes `PoolElementStructurePiece`, `MutableObject`, depth, the rigid flag, `LevelHeightAccessor`, `RandomState`, `PoolAliasLookup`, and `LiquidSettings`. The overlap and piece-recording wraps target that descriptor and capture the candidate piece `BoundingBox` as a local.
- A child attached inside its own parent piece runs against vanilla's per-piece `sourceFree` shape, which the octree does not model. Those calls are left alone, and pieces placed that way are always inside the parent box, which is in the octree, so the carrier path stays correct without them.

### Layout

- Piece overlap uses a box octree. A candidate is tested against nearby pieces on the 0.25-deflated box, and the accept or reject answer matches vanilla AABB checks.
- Piece bounds are six doubles in one flat array per leaf, not `AABB` objects, so a scan walks contiguous memory and never dereferences a box. The duplicate check compares those doubles instead of boxing them through `AABB.equals`.
- An octant is only created once some piece reaches it. Empty octants cost no object and no boundary test per query, which is the common case when pieces are small against a large structure box.
- Inserting a piece and testing one allocate nothing. The `AABB.of` copy and the 0.25 deflate are computed straight off the piece `BoundingBox`.
- Octree nodes do not split when a half-extent is under 2 blocks.
- Accepted pieces are recorded on `Shapes.joinUnoptimized` (`require = 1`), the 26.3 accept path, and the carrier is returned so the octree keeps the same contents the `VoxelShape` would have carried.
- `JigsawBlock.canAttach` uses Argon's name-first matcher. Vanilla reads the front and the top out of two properties per block; both live in `ORIENTATION`, so one lookup per block yields both.
- Layout counters are `LongAdder`, not `AtomicLong`, because they are bumped once per candidate piece and worldgen runs that loop across chunk threads.

### Frame Cadence

- The interval is cached until Max Framerate changes, and the clock advances to the target time so the cap does not drift. A cap change or a stall longer than one frame resets it.
- Caps of 260 and above, and non-positive caps, stay on vanilla `FramerateLimiter`.
- The stretch that is parked and the stretch that is spun is no longer a fixed 1 ms. Park granularity belongs to the kernel and the scheduler, so a window that is too small means the park lands late and the frame goes out late, and one that is too large burns a core on the same deadline. The window starts at 1 ms, grows by however late a park came back, gives half of any unused stretch back, stays between 20 µs and 1 ms, and resets when the cap changes.
- The busy-spin is skipped if the park already woke at or past the target, and a spurious wakeup re-parks instead of spinning through the remaining interval.
- `FrameCadence.release` returns immediately when the clock is already released for that cap. `CadenceMixin` calls it every frame on the uncapped path, so the common case no longer reads `System.nanoTime()` and rewrites four fields per frame. Behaviour is unchanged: a cap change or a switch from a paced cap still resets the clock.
- `FrameCadence.release` hands the clock back when Max Framerate returns to a cap vanilla keeps. Without it, the interval cache still held the cap Argon last paced, so re-enabling that same cap compared against a clock from however long ago the setting was off and skipped the wait.

### Debug Line

- F3 left column shows `Argon-Quilt (version)` on Quilt and `Argon-Fabric (version)` on Fabric. Colors stay aqua and green.
- F3 no longer stacks the brand line on every `extractLines` batch. Extra brand lines are stripped and only one is written per overlay pass.
- 26.3 calls `extractLines` more than once per frame and only the left batch can use the line, so the text is built when a brand slot is actually filled rather than on every call.
- The layout counters sit still across most frames, so the line is cached until one of them moves. The text and the counts it was built from are held together so a line can never disagree with its own numbers.
- While Argon paces frames, F3 also shows the smoothed frame-release jitter and the current spin window in microseconds, so you can see how well the scheduler is landing parks on this machine. It is read-only telemetry; nothing paces on it, and it disappears when vanilla keeps the cap.
- Loader brand is resolved once at class init.
- The line is client-only.

### Performance

- `BoxOctree` nodes hold their bounds as doubles instead of keeping an `AABB`, so a subdivision no longer allocates an `AABB` per octant. `boundaryContains` uses the same half-open comparison as `AABB.contains`.
- Octree leaves start at four boxes and grow by doubling instead of reserving sixteen up front and growing linearly, which cuts allocation for the many leaves that hold only a few pieces.
- `TrojanVoxelShape` shares one placeholder `DiscreteVoxelShape` across instances instead of building one per structure start.

### Build

- `BitwiseMath` is now `argon.util.Arithmetic`. It is Argon's own integer helper set: ordering goes through `Integer.compare`, and the mask, branchless select, and floor and ceiling division helpers are documented against the overflow that subtract-then-shift runs into.
- The `-Xlint:all -Werror` build is clean, and `build.gradle` now passes both to every `JavaCompile`, so a warning is a build failure rather than something to notice later. The source carries no `@SuppressWarnings` and pulls in no `MutableObject`, so the deprecated commons-lang3 getter is out of the picture too.
- Source files end with a newline and carry no tabs or trailing whitespace.
- Homepage, sources, and issues point at https://github.com/hasaanamerravid-source/Argon-Performance-Fabric.
- Windows wrapper, license packed in the jar, and Java 25 toolchain resolver configured.
- Quilt keeps using `fabric.mod.json` so the mod is not registered twice.
- Export no longer ships `build/`, `.gradle/`, or `logs/` output.
- JUnit 5 is wired in, and `argon.mainClasses` and `argon.mainResources` are passed to the test JVM so tests read the compiled output rather than a re-derived path.
- `MixinInjectionTest` reads mixin annotations as CLASS-retained data and resolves handler `@Local` parameters against the target method's local variable table, so it validates the capture that MixinExtras will actually perform.
- The test logging syntax in `build.gradle` no longer uses the removed assignment form.

### Fixed

- The octree no longer answers differently depending on how full it is. A piece that never reaches the region the tree was built around was kept in the root's leaf array until the node subdivided, and a subdivision then pushed it into no octant, so the same piece was found before the split and lost after it. `addBox` now refuses a box that does not reach the node it is offered to, so the answer is the same at any size.
- The jigsaw `@Local` captures are named. `targetBB` in `tryPlacingChildren` is the fourth `BoundingBox` local in scope, and the implicit form was ambiguous against `sourceBB`, `hackBox`, and `rawTargetBB`. A mixin whose capture is ambiguous is dropped at apply time with the rest of the mixins, which would have left the piece-recording wrap unwrapped.
- `LoaderNames.present` catches `LinkageError` as well as `ClassNotFoundException`, so a mod whose class is present but fails to link is reported as absent instead of propagating out of the brand-line lookup.
- `ArgonProfiler` reports `OCTREE_CHECKS_SAVED` as a real counter, and `ArgonDebugLines.isBrandLine` recognises a full Argon brand line.



## 0.2.3

- Frame cadence caches the interval until Max Framerate changes, and advances the clock to the target time so the cap does not drift
- A stall longer than one frame still resets the clock. Argon does not try to catch up
- Caps of 260 and above, and non-positive caps, stay on vanilla `FramerateLimiter`
- Tried pool elements are tracked by identity. Equal-but-distinct elements are no longer treated as already tested
- The piece-carrier shape uses a 1x1x1 discrete shape instead of a zero-size shape
- Octree extents round away from zero, duplicate boxes are not inserted twice, and overlap uses one shared test
- Jigsaw name is checked before the orientation lookup. Attach rules are unchanged
- F3 left column shows only Argon-Fabric (version) or Argon-NeoForge (version). Colors stay aqua and green
- Mod menu homepage and issues links point at the main GitHub repository
- Version metadata is 0.2.3
- Jigsaw code is Argon's own. References to Structure Layout Optimizer were removed

## 0.2.2

- Restored the previous frame cadence. It keeps a frame clock, resets on a cap change or a stall, and leaves Max Framerate of 260 and above to vanilla
- Renamed the feature to frame cadence
- Removed the 0.2.1 limiter, which rewrote `lastPaceTime` before the wait and paced every positive cap

## 0.2.1

- Added a hybrid sleep on `FramerateLimiter.limitDisplayFPS`. Replaced in 0.2.2

## 0.2.0

- Removed the jigsaw depth cap, piece-depth cap, and fortress, mineshaft, and stronghold piece budget. Those limits changed vanilla structure size and could omit a stronghold portal room
- Removed `config/argon.json` and the Sodium limit page. Old config files are ignored
- Added a lite jigsaw layout path. Piece intersection uses a box octree, blocked rigid children are skipped, and duplicate pool elements are not retested
- Kept the vanilla random sequence on the skip paths, so structure layout stays seed-compatible
- Did not add pool-weight deduplication, template palette replacement, or processor bounds pruning
- Mod loads on the dedicated server as well as the client. The F3 line and frame cadence are client-only
- Descriptors checked against Minecraft 26.3 `JigsawPlacement` and `JigsawPlacement$Placer`

## 0.1.8

- Fixed a crash the moment a jigsaw structure generated. The `JigsawPlacement.addPieces` mixin targeted the wrong package for `DimensionPadding`
- Added `tools-check-mixin-descriptors.py`
- Sodium page exposed jigsaw depth, piece depth, and piece budget as sliders
- Java 25 toolchain pinned in the build

## 0.1.7

- Compile and depend on Java 25 so stock 26.3 launches can load the jar

## 0.1.6

- Unlimited FPS left vanilla `FramerateLimiter` alone
- `pieceDepth` range 4-50, default 16

## 0.1.5

- Piece depth cap for mineshaft, stronghold, and nether fortress

## 0.1.4

- Jigsaw `maxDepth` cap

## 0.1.2

- Frame cadence on `FramerateLimiter.limitDisplayFPS`

## 0.1.0

- Version reset

