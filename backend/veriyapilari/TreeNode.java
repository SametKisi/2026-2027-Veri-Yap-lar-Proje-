package backend.veriyapilari;

import backend.model.Otel;

public class TreeNode {

    public Otel otel;
    public TreeNode left;
    public TreeNode right;

    public TreeNode(Otel otel) {
        this.otel = otel;
        this.left = null;
        this.right = null;
    }
}