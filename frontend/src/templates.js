// Starter code for each editor tab. Java is shown for reference only: it is the host side.

export const TABS = [
  { id: 'python', label: 'Python', language: 'python', runnable: true },
  { id: 'javascript', label: 'JavaScript', language: 'javascript', runnable: true },
  { id: 'java', label: 'Java', language: 'java', runnable: false },
];

export const TEMPLATES = {
  python: `# Pricing algorithm - runs inside the JVM through GraalPy
def price(base, qty, discount=0.1):
    return base * qty * (1 - discount)

print("Total:", price(100, 3))
`,
  javascript: `// Custom validation - runs inside the JVM through GraalJS
const validate = (qty) => qty > 0 && qty <= 100;

console.log("Quantity 3 valid:", validate(3));
console.log("Quantity 500 valid:", validate(500));
`,
  java: `// Host side (view only): the Spring Boot service evaluates your scripts like this.
Context ctx = sandbox.create(Language.PYTHON, out, err);
Watchdog.Guard guard = watchdog.arm(ctx);

try (ctx) {
    ctx.getBindings("python").putMember("order", order);   // share a Java map
    ctx.eval("python", request.code());
} finally {
    guard.disarm();
}
`,
};

// Uses the mock MongoDB client that the Java backend injects as "db".
export const DATA_EXAMPLE = `# 'db' is a mock MongoDB client supplied by Java.
# Java fetches the documents, Python processes them in the same JVM.
total = 0
for product in db.find("products", "category", "electronics"):
    value = product["price"] * product["stock"]
    total += value
    print(product["name"], "stock value:", value)

print("Electronics stock value:", total)
`;
