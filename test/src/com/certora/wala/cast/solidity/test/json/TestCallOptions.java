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
import org.json.JSONObject;

import com.jayway.jsonpath.DocumentContext;

/**
 * Expressions written in call options. In {@code x.call{value: v}("")} the options used to be
 * skipped, so an amount computed only inside the braces was never evaluated and got no direction
 * (the refund {@code msg.value - n * price} of the NFT sale Pochi). The option values are now
 * evaluated before the call, and the call keeps its callee, its arguments and its result.
 */
public class TestCallOptions extends AbstractJsonTest {

	@Override
	protected String testDir() {
		return "test/data/CallOptions";
	}

	@Override
	public void checkResult(DocumentContext jsonParser) {
		expectRounding(jsonParser, "refundInOption", "msg.value - n * p", "Up");
		expectRounding(jsonParser, "refundViaLocal", "msg.value - n * p", "Up");
		expectRounding(jsonParser, "twoOptions", "amount / 4", "Down");
		expectRounding(jsonParser, "twoOptions", "gasLimit - gasLimit / 64", "Up");
		expectRounding(jsonParser, "resultWithOption", "gasLimit / 2", "Down");
		expectReturn(jsonParser, "resultWithOption", "Down");
		expectReturn(jsonParser, "resultWithoutOption", "Down");
	}

	/** Every analysis of {@code fn} records {@code source} with the given direction. */
	private void expectRounding(DocumentContext jsonParser, String fn, String source, String direction) {
		JSONArray all = jsonParser.read("$.graphs[*].nodes[*].metadata[?(@.method == '<Code body of function " + fn + ">')].roundings");
		assert !all.isEmpty() : fn + " not analyzed";
		for (Object o : all) {
			JSONObject roundings = (JSONObject) o;
			String found = null;
			for (String pos : roundings.keySet()) {
				JSONObject r = roundings.getJSONObject(pos);
				if (source.equals(r.optString("source"))) {
					found = r.getString("rounding");
				}
			}
			assert direction.equals(found) : fn + ": " + source + " should be " + direction + ", got " + found;
		}
	}

	private void expectReturn(DocumentContext jsonParser, String fn, String direction) {
		JSONArray all = jsonParser.read("$.graphs[*].nodes[*].metadata[?(@.method == '<Code body of function " + fn + ">')].return");
		assert !all.isEmpty() : fn + " not analyzed";
		for (Object r : all) {
			assert direction.equals(r) : fn + " should return " + direction + ", got " + all;
		}
	}
}
