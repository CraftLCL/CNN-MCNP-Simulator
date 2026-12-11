package org.gawainli.csnp.entity;

import lombok.Data;

import java.util.List;

@Data
public class MoleculeInput {
    private List<Molecule> molecules;
    private String targetMembraneName;

    public MoleculeInput(List<Molecule> molecules, String targetMembraneName) {
        this.molecules = molecules;
        this.targetMembraneName = targetMembraneName;
    }

    public void sendMolecules(Env env) {
        Membrane targetMembrane = env.getMembranes().get(targetMembraneName);
        if (targetMembrane != null) {
            for (Molecule molecule : molecules) {
                targetMembrane.addMolecule(molecule.getName(), molecule.getCount());
                System.out.println("Sending molecule: " + molecule.getName() + ", count: " + molecule.getCount() + " to target membrane: " + targetMembraneName);
            }
        } else {
            System.out.println("Target membrane not found: " + targetMembraneName);
        }
    }
}
