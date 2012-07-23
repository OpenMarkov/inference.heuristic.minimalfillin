package org.openmarkov.inference.heuristic.minimalFillIn;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashSet;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.util.UtilTestMethods;

/** @author marias */
public class MinimalFillInTest {

	MinimalFillIn heuristic;
	
	ProbNet probNet;
	
	@Before
	public void setUp() throws Exception {
		probNet = UtilTestMethods.createProbNet("A", "B", "C", "D", "E", "F", "G");
		UtilTestMethods.addLink(probNet, "A", "B", false);
		UtilTestMethods.addLink(probNet, "B", "C", false);
		UtilTestMethods.addLink(probNet, "C", "D", false);
		UtilTestMethods.addLink(probNet, "D", "E", false);
		UtilTestMethods.addLink(probNet, "E", "F", false);
		UtilTestMethods.addLink(probNet, "E", "G", false);
		UtilTestMethods.addLink(probNet, "C", "G", false);
		UtilTestMethods.addLink(probNet, "E", "C", false);
		UtilTestMethods.addLink(probNet, "F", "A", false);
		UtilTestMethods.addLink(probNet, "G", "B", false);
		ArrayList<ArrayList<Variable>> listOfListsOfVariables = new ArrayList<ArrayList<Variable>>(1);
		ArrayList<Variable> listOfVariables = probNet.getVariables();
		listOfListsOfVariables.add(listOfVariables);
		heuristic = new MinimalFillIn(probNet, listOfListsOfVariables);
	}

	@Test
	public final void testGetVariableToDelete() throws ProbNodeNotFoundException {
		assertTrue(heuristic.getVariableToDelete().getName().contentEquals("D")); // Filling D = 0
		
		// Filling A = G = F = 1
		HashSet<Variable> variables = new HashSet<Variable>();
		variables.add(heuristic.getVariableToDelete());
		variables.add(heuristic.getVariableToDelete());
		variables.add(heuristic.getVariableToDelete());
		assertTrue(variables.contains(probNet.getVariable("A")));
		assertTrue(variables.contains(probNet.getVariable("G")));
		assertTrue(variables.contains(probNet.getVariable("F")));
		
		assertTrue(heuristic.getVariableToDelete().getName().contentEquals("B")); // Filling B = 2

		assertTrue(heuristic.getVariableToDelete().getName().contentEquals("C")); // Filling C = 3

		assertTrue(heuristic.getVariableToDelete().getName().contentEquals("F")); // Filling F = 4
	}

}
