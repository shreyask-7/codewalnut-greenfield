const perfDb = db.getSiblingDB("catalog_perf");
const products = perfDb.products;

products.drop();

const categories = ["TOOLS", "OFFICE", "ELECTRONICS"];

const documents = [];

for (let i = 0; i < 10000; i++) {
    const name = (i % 5 === 0 ? "Alpha Widget " : "Beta Widget ") + i;

    documents.push({
        _id: "PERF-" + i,
        name,
        nameKey: name.toLowerCase(),
        category: categories[i % 3],
        priceCents: 1000 + i,
        active: i % 7 !== 0,
    });
}

products.insertMany(documents);

products.createIndex(
    { active: 1, nameKey: 1, _id: 1 },
    { name: "idx_active_name_id" }
);

products.createIndex(
    { active: 1, category: 1, nameKey: 1, _id: 1 },
    { name: "idx_active_category_name_id" }
);

const filter = {
    active: true,
    category: "TOOLS",
    nameKey: { $regex: "^\\Qalpha\\E" }
};

function report(label, explainResult) {
    const stages = Array.isArray(explainResult.stages)
        ? explainResult.stages
        : [];

    const cursorStage = stages.find(
        stage => stage.$cursor
    )?.$cursor;

    const stats =
        explainResult.executionStats ??
        cursorStage?.executionStats;

    const planner =
        explainResult.queryPlanner ??
        cursorStage?.queryPlanner;

    print("\n" + label);

    printjson({
        nReturned: stats?.nReturned,
        keysExamined: stats?.totalKeysExamined,
        docsExamined: stats?.totalDocsExamined,
        executionTimeMs: stats?.executionTimeMillis,
        winningPlan: planner?.winningPlan
    });
}

print("Diagnostic products: " + products.countDocuments({}));

const pageExplain = products
    .find(filter)
    .sort({ nameKey: 1, _id: 1 })
    .skip(0)
    .limit(2)
    .explain("executionStats");

report("PAGE FETCH", pageExplain);

const countExplain = products
    .explain("executionStats")
    .aggregate([
        { $match: filter },
        { $count: "total" }
    ]);

report("COUNT", countExplain);