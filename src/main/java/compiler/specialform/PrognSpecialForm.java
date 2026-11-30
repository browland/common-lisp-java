package compiler.specialform;

import compiler.treewalker.CompilerBackend;
import compiler.treewalker.TreeWalker;
import syntaxtree.Node;
import syntaxtree.RList;

public class PrognSpecialForm implements SpecialForm {
    @Override
    public void walkTree(RList rlist, TreeWalker treeWalker, CompilerBackend backend) {
        // Evaluate each form one by one, and the result is the last value.

        for (Node node : rlist.nodes().subList(1, rlist.size())) {
            treeWalker.walkTree(node);
        }
    }
}
