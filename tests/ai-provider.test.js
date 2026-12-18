import test from "node:test";
import assert from "node:assert/strict";
import { isComplexRequest } from "../ai/provider.js";

test("classifies ordinary Persian chat as a simple request", () => {
  assert.equal(isComplexRequest("سلام آوا، حالت چطوره؟"), false);
});

test("classifies code review and long prompts as complex", () => {
  assert.equal(isComplexRequest("لطفاً بررسی کد و اشکال‌زدایی کن"), true);
  assert.equal(isComplexRequest("x".repeat(701)), true);
});
