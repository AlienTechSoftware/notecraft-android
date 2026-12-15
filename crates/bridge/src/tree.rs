//! The notebook tree's structure, answered in Rust: which notebook holds a node, and a node's
//! parent. The Kotlin app keeps the nodes themselves; it asks here by path.

use serde_json::Value;
use std::sync::Arc;

/// The tree the bridge sent, as paths and children only.
#[derive(uniffi::Object)]
pub struct TreeIndex {
    roots: Vec<Node>,
}

#[derive(Clone, Debug, PartialEq)]
struct Node {
    path: String,
    children: Vec<Node>,
}

impl Node {
    fn parse(value: &Value) -> Option<Node> {
        Some(Node {
            path: value.get("path")?.as_str()?.to_string(),
            children: value.get("children").and_then(Value::as_array).map(|c| c.iter().filter_map(Node::parse).collect()).unwrap_or_default(),
        })
    }

    /// This node or one below it has [path].
    fn contains(&self, path: &str) -> bool {
        self.path == path || self.children.iter().any(|c| c.contains(path))
    }

    /// The path of the node whose child is at [path], searching below this node.
    fn parent_of(&self, path: &str) -> Option<String> {
        self.children.iter().find_map(|c| if c.path == path { Some(self.path.clone()) } else { c.parent_of(path) })
    }
}

impl TreeIndex {
    fn from_json(json: &str) -> Self {
        let roots = serde_json::from_str::<Vec<Value>>(json).map(|v| v.iter().filter_map(Node::parse).collect()).unwrap_or_default();
        Self { roots }
    }

    fn notebook_path(&self, path: &str) -> Option<String> {
        self.roots.iter().find(|n| n.contains(path)).map(|n| n.path.clone())
    }

    fn parent_path(&self, path: &str) -> Option<String> {
        self.roots.iter().find_map(|n| n.parent_of(path))
    }
}

#[uniffi::export]
impl TreeIndex {
    /// Builds the index from the tree JSON the bridge's `tree_json` returns.
    #[uniffi::constructor]
    pub fn new(tree_json: String) -> Arc<Self> {
        Arc::new(Self::from_json(&tree_json))
    }

    /// The path of the top-level notebook holding [path] (or the notebook itself), if any.
    pub fn notebook_of(&self, path: String) -> Option<String> {
        self.notebook_path(&path)
    }

    /// The path of the node whose child is [path]: a page's section or parent page, a section's
    /// notebook or group. None for a notebook or an unknown path.
    pub fn parent_of(&self, path: String) -> Option<String> {
        self.parent_path(&path)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    const TREE: &str = r#"[
        {"path":"trip","kind":"notebook","children":[
            {"path":"trip/a","kind":"section","children":[
                {"path":"trip/a/p1","kind":"page","children":[
                    {"path":"trip/a/p1/sub","kind":"page","children":[]}
                ]},
                {"path":"trip/a/p2","kind":"page","children":[]}
            ]},
            {"path":"trip/b","kind":"section-group","children":[
                {"path":"trip/b/c","kind":"section","children":[]}
            ]}
        ]},
        {"path":"work","kind":"notebook","children":[]}
    ]"#;

    #[test]
    fn a_page_belongs_to_its_notebook() {
        let t = TreeIndex::from_json(TREE);
        assert_eq!(t.notebook_path("trip/a/p2").as_deref(), Some("trip"));
        assert_eq!(t.notebook_path("trip/a/p1/sub").as_deref(), Some("trip"));
        assert_eq!(t.notebook_path("trip").as_deref(), Some("trip"));
        assert_eq!(t.notebook_path("nowhere"), None);
    }

    #[test]
    fn parents_are_the_node_above() {
        let t = TreeIndex::from_json(TREE);
        assert_eq!(t.parent_path("trip/a/p2").as_deref(), Some("trip/a"));
        assert_eq!(t.parent_path("trip/a/p1/sub").as_deref(), Some("trip/a/p1"));
        assert_eq!(t.parent_path("trip/b/c").as_deref(), Some("trip/b"));
        assert_eq!(t.parent_path("trip/b").as_deref(), Some("trip"));
        assert_eq!(t.parent_path("trip"), None, "a notebook has no parent");
        assert_eq!(t.parent_path("nowhere"), None);
    }

    #[test]
    fn bad_json_is_an_empty_tree() {
        let t = TreeIndex::from_json("not json");
        assert_eq!(t.notebook_path("trip"), None);
        assert_eq!(t.parent_path("trip/a"), None);
    }
}
