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
import java.util.HashSet;

import javax.swing.event.UndoableEditEvent;

import org.openmarkov.core.exception.CanNotDoEditException;
import org.openmarkov.core.exception.ConstraintViolationException;
import org.openmarkov.core.exception.NonProjectablePotentialException;
import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.exception.WrongCriterionException;
import org.openmarkov.core.inference.heuristic.EliminationHeuristic;
import org.openmarkov.core.model.graph.Node;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.Variable;

/** Chooses the node that adds less links in network when eliminated.
 * @author marias */
public class MinimalFillIn extends EliminationHeuristic {

	
	// Constructor
	public MinimalFillIn(ProbNet probNet, 
			ArrayList<ArrayList<Variable>> variablesToEliminate) {
		super(probNet, variablesToEliminate);
	}

	// Methods
	/** @return Variable with minimal fill-in. */
	public Variable getVariableToDelete() {
		int i = variablesToEliminate.size();
		ArrayList<Variable> lastArray = null;
		do {
			lastArray = variablesToEliminate.get(--i);
		} while (lastArray.size() == 0 && i > 0);
		
		ArrayList<Node> nodesToDelete = new ArrayList<Node>();
		for (Variable variable : lastArray) {
			nodesToDelete.add(probNet.getProbNode(variable).getNode());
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
		
		Variable variable = null;
		if (minNode != null) {
			variable = ((ProbNode)(minNode.getObject())).getVariable();
		}
		return variable;
	}

	/** @param node. <code>Node</code>
	 * @return Fill-in of node = number of links that need to be added to the 
	 *  graph due to its elimination. */
	private int getFillIn(Node node) {
		HashSet<Node> neighbors = new HashSet<Node>(node.getNeighbors());
		int fillIn = 0;
		for (Node neighbor : neighbors) {
			ArrayList<Node> neighborsOfNeighbor = neighbor.getNeighbors();
			int linksAdded = neighborsOfNeighbor.size();
			for (Node neighborOfNeighbor : neighborsOfNeighbor) {
				if (neighbors.contains(neighborOfNeighbor) || node == neighborOfNeighbor) {
					linksAdded--;
				}
			}
			fillIn += linksAdded;
		}
		return fillIn / 2;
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
