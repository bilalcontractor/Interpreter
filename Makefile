# Build output goes here (already ignored by .gitignore)
BUILD_DIR := build
SRC_DIR   := src

SOURCES := $(wildcard $(SRC_DIR)/*.java)
MAIN    := Lox

.PHONY: all run ast clean

all: $(BUILD_DIR)/.compiled

# Recompile everything whenever any source file changes
$(BUILD_DIR)/.compiled: $(SOURCES)
	@mkdir -p $(BUILD_DIR)
	javac -d $(BUILD_DIR) $(SOURCES)
	@touch $@

# Start the REPL, or run a script with: make run FILE=path/to/script.lox
run: all
	java -cp $(BUILD_DIR) $(MAIN) $(FILE)

# Regenerate src/Expr.java and src/Stmt.java from tool/GenerateAst.java
ast:
	@mkdir -p $(BUILD_DIR)
	javac -d $(BUILD_DIR) tool/GenerateAst.java
	java -cp $(BUILD_DIR) tool.GenerateAst $(SRC_DIR)

clean:
	rm -rf $(BUILD_DIR)
