package com.kinaj.urpbuilds.catalog;

import com.kinaj.urpbuilds.build.builder.StructureBuilder;

import java.util.List;

public record BuildType(
		String id,
		String displayName,
		List<String> aliases,
		StructureBuilder builder
) {
}
