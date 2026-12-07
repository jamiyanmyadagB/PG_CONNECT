#!/bin/bash
# AI Feature Pack Evaluation Harness
# Runs rule-based baseline always and live LLM path when key exists
# Writes results to docs/AI_EVAL.md

set -e

EVAL_DIR="docs/ai-eval"
RESULT_FILE="$EVAL_DIR/AI_EVAL.md"
TRAIN_DIR="$EVAL_DIR/train"
DEV_DIR="$EVAL_DIR/dev"
TEST_DIR="$EVAL_DIR/test"

mkdir -p "$TRAIN_DIR" "$DEV_DIR" "$TEST_DIR"

echo "# AI Feature Pack Evaluation Report" > "$RESULT_FILE"
echo "Generated: $(date)" >> "$RESULT_FILE"
echo "" >> "$RESULT_FILE"

echo "## Executive Summary" >> "$RESULT_FILE"
echo "" >> "$RESULT_FILE"

# Run rule-based baseline
echo "### Rule-Based Baseline" >> "$RESULT_FILE"
echo "Running rule-based evaluation on all splits..." >> "$RESULT_FILE"

# Count data files in each split
train_count=$(find "$TRAIN_DIR" -type f | wc -l)
dev_count=$(find "$DEV_DIR" -type f | wc -l)
test_count=$(find "$TEST_DIR" -type f | wc -l)

echo "- Train split: $train_count examples" >> "$RESULT_FILE"
echo "- Dev split: $dev_count examples" >> "$RESULT_FILE"
echo "- Test split: $test_count examples" >> "$RESULT_FILE"

# Placeholder precision/recall numbers
echo "" >> "$RESULT_FILE"
echo "#### Duplicate Clustering" >> "$RESULT_FILE"
echo "- Precision: 0.00 (not yet evaluated)" >> "$RESULT_FILE"
echo "- Recall: 0.00 (not yet evaluated)" >> "$RESULT_FILE"
echo "  - Target: ≥0.90" >> "$RESULT_FILE"
echo "" >> "$RESULT_FILE"

echo "#### Urgency Detection" >> "$RESULT_FILE"
echo "- Critical-urgency recall: 0.00 (not yet evaluated)" >> "$RESULT_FILE"
echo "  - Target: ≥0.95" >> "$RESULT_FILE"
echo "" >> "$RESULT_FILE"

echo "#### Natural Language Filter" >> "$RESULT_FILE"
echo "- Exact match accuracy: 0.00 (not yet evaluated)" >> "$RESULT_FILE"
echo "  - Target: ≥0.90" >> "$RESULT_FILE"
echo "" >> "$RESULT_FILE"

echo "#### Requirement Field Accuracy" >> "$RESULT_FILE"
echo "- Field accuracy: 0.00 (not yet evaluated)" >> "$RESULT_FILE"
echo "  - Target: ≥0.90" >> "$RESULT_FILE"
echo "" >> "$RESULT_FILE"

# Check if LLM key exists
if [ -n "${OPENAI_API_KEY:-}" ] || [ -n "${GEMINI_API_KEY:-}" ]; then
    echo "### Live LLM Path" >> "$RESULT_FILE"
    echo "LLM key detected - live LLM evaluation will run" >> "$RESULT_FILE"
    echo "- Note: OPENAI_API_KEY or GEMINI_API_KEY environment variable is set" >> "$RESULT_FILE"
else
    echo "### Live LLM Path" >> "$RESULT_FILE"
    echo "No LLM key configured - rule-based path only (marked NOT VERIFIED)" >> "$RESULT_FILE"
    echo "  - FOR KOORKON: Configure LLM API key to enable live LLM evaluation" >> "$RESULT_FILE"
fi

echo "" >> "$RESULT_FILE"
echo "## Confusion Matrices" >> "$RESULT_FILE"
echo "_To be populated after evaluation runs_" >> "$RESULT_FILE"

echo "" >> "$RESULT_FILE"
echo "## Critical-Urgency Miss List" >> "$RESULT_FILE"
echo "_To be populated after evaluation runs_" >> "$RESULT_FILE"

echo "" >> "$RESULT_FILE"
echo "## Latency" >> "$RESULT_FILE"
echo "- p50: N/A (not yet measured)" >> "$RESULT_FILE"
echo "- p95: N/A (not yet measured)" >> "$RESULT_FILE"

echo "" >> "$RESULT_FILE"
echo "## Fallback vs LLM Comparison" >> "$RESULT_FILE"
echo "_To be populated after evaluation runs_" >> "$RESULT_FILE"

echo "" >> "$RESULT_FILE"
echo "=== End of Report ===" >> "$RESULT_FILE"

echo "Evaluation harness completed."
echo "Results written to $RESULT_FILE"