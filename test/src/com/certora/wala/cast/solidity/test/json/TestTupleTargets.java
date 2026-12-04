/*
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0 which is available at
 * http://eclipse.org.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: {name license(s), version(s), and
 * exceptions or additional permissions here}.
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package com.certora.wala.cast.solidity.test.json;

import org.json.JSONArray;

import com.jayway.jsonpath.DocumentContext;

/**
 * A tuple assigned to targets other than local variables. {@code (s.a, s.b) = f()} used to write
 * only local variables, so a struct member, an array element or a state variable never received
 * its component and a later read of the member was exact (the fee split of the reflection token
 * $SOCIAL, kept in a memory struct). Each target now gets the write a plain assignment would make.
 */
public class TestTupleTargets extends AbstractJsonTest {

	@Override
	protected String testDir() {
		return "test/data/TupleTargets";
	}

	@Override
	public void checkResult(DocumentContext jsonParser) {
		expect(jsonParser, "memberUp", "Up");
		expect(jsonParser, "memberDown", "Down");
		expect(jsonParser, "mixedMember", "Up");
		expect(jsonParser, "mixedLocal", "Down");
		expect(jsonParser, "skipped", "Down");
		expect(jsonParser, "literal", "Down");
		// an array has one direction for all its elements: Up and Down written, so neither holds
		expect(jsonParser, "elements", "Inconsistent");
		expect(jsonParser, "localUp", "Up");
		expect(jsonParser, "localDown", "Down");
		// state variables as targets are accepted; reading one back is a storage read
		expect(jsonParser, "stateTargets", "Neither");
	}

	private void expect(DocumentContext jsonParser, String fn, String direction) {
		JSONArray all = jsonParser.read("$.graphs[*].nodes[*].metadata[?(@.method == '<Code body of function " + fn + ">')].return");
		assert !all.isEmpty() : fn + " not analyzed";
		for (Object r : all) {
			assert direction.equals(r) : fn + " should return " + direction + ", got " + all;
		}
	}
}
