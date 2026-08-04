package ru.kinaj.urpbuilds.gen;

import java.util.Random;

import ru.kinaj.urpbuilds.query.BuildQuery;

/**
 * Builds one kind of structure.
 *
 * <p>Dimensions are asked for first and separately, because the caller needs the footprint to decide where
 * to put the structure and how much terrain to level before any block is drawn.
 */
public interface Generator {
	Dimensions dimensions(BuildQuery query, Random random);

	void generate(BuildContext context);
}
