import synth.*;

import javax.swing.*;
import java.awt.*;


public class Project6 extends Synth
    {
    public static void main(String[] args) 
        {
        Synth.run(new Project6(), args);
        }

    public void setup() 
        {
        // IMPLEMENT ME
        
        // Make a JFrame as usual
            JFrame frame = new JFrame();
        // Make a Box called "Output" and put it in the JFrame
            Box output_box = new Box(BoxLayout.X_AXIS);
            frame.setContentPane(output_box);
        // Build a MidiUnit
            MidiUnit midiunit = new MidiUnit(getMidi());
            units.add(midiunit);
        // Build a Gate
            Gate gate = new Gate(midiunit);
            units.add(gate);
        // Make a Sinc.  I'd do new Sinc("foo.wav", Sinc.class);
            Sinc sinc = new Sinc("foo.wav", Sinc.class);
        // Set the output to the Sinc
            setOutput(sinc);
        // Set its frequency and gate as usual
        // Make an oscilloscope for the sinc
            Oscilloscope oscope = new Oscilloscope();
            Oscilloscope.OUnit ounit = oscope.getUnit();
            units.add(ounit);
            output_box.add(oscope);
            ounit.setAmplitudeUnit(sinc);
        // Pack and display the JFrame
            frame.pack();
            frame.setVisible(true);
        }
        
    }

