/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

package org.openmarkov.inference.heuristic.minimalFillIn;

import java.util.ArrayList;

import javax.swing.event.UndoableEditEvent;

import org.openmarkov.core.action.PNUndoableEditEvent;
import org.openmarkov.core.exception.CanNotDoEditException;
import org.openmarkov.core.exception.ConstraintViolationException;
import org.openmarkov.core.exception.NonProjectablePotentialException;
import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.exception.WrongCriterionException;
import org.openmarkov.core.inference.heuristic.EliminationHeuristic;
import org.openmarkov.core.model.graph.Graph;
import org.openmarkov.core.model.graph.Node;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.Variable;


/** Chooses the node that adds less links in network when eliminated.sss */
public class MinimalFillIn extends EliminationHeuristic {

	
	// Constructor
	public MinimalFillIn(ProbNet probNet, 
			ArrayList<Variable> variablesToEliminate) {
		super(probNet, variablesToEliminate);
	}

	// Methods
	/** @return Variable with minimal fill-in. */
	public Variable getVariableToDelete() {
		Graph graph = probNet.getGraph();
		ArrayList<Node> nodes = graph.getNodes();
		ArrayList<Node> nodesToDelete = new ArrayList<Node>();
		for (Node node : nodes) {
			if (variablesToEliminate.contains(
					((ProbNode)node.getObject()).getVariable())) {
				nodesToDelete.add(node);
			}
		}
		int minimalFillIn = Integer.MAX_VALUE;
		Node minNode = null;
		for (Node node : nodesToDelete) {
			int fillIn = getFillIn(node);
			if (fillIn == 0) {
				minNode = node;
			} else if (fillIn < minimalFillIn) {
				minimalFillIn = fillIn;
				minNode = node;
			}
		}
		if (minNode != null) {
			return ((ProbNode)(minNode.getObject())).getVariable();
		}
		return null;
	}

	/** @param node. <code>Node</code>
	 * @return Fill-in of node = number of links that need to be added to the 
	 *  graph due to its elimination. */
	private int getFillIn(Node node) {
		ArrayList<Node> siblings = node.getSiblings();
		int numSiblings = siblings.size();
		int fillIn = 0;
		for (int i = 0; i < numSiblings - 1; i++) {
			Node node1 = siblings.get(i);
			for (int j = i + 1; j < numSiblings; j++) {
				Node node2 = siblings.get(j);
				if (!node1.isSibling(node2)) {
					fillIn++;
				}
			}
		}
		return fillIn;
	}

	@Override
	public void undoableEditWillHappen(UndoableEditEvent event)
			throws ConstraintViolationException, CanNotDoEditException,
			NotEnoughMemoryException, NonProjectablePotentialException,
			WrongCriterionException {
		// Does nothing
	}

	@Override
	public void undoEditHappened(UndoableEditEvent event) {
		// TODO Auto-generated method stub
		
	}
	
}
