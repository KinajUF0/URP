package com.kinaj.urpbuilds.build;

import java.util.List;

/** Produces the list of block placements for one structure type given a build context. */
public interface StructureGenerator {
	List<Placement> generate(BuildContext context);
}
