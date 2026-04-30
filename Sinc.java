/*
  Copyright 2023 by Sean Luke and Vi Hoyle
  Please see us for licensing beyond use in CS 499 / 695
*/

import synth.*;

import java.io.*;
import java.util.*;

/**
   SINC is an oscillator which plays a sound sample with Sinc interpolation.
        
   <p>Sinc samples can have loop points (or not, in which case the loop point is NO_LOOPING).
   A loop point is the point to loop back to after the sample is exhausted.  Sinc does
   not verify that this point matches up with the sample, so it would be good if you manually
   verified (for example) that both had values of 0.
        
   <p>Sinc can be set to FREE, which means that it does not reset its sample on gate.
        
   <p>Sinc has an OFFSET, which is added to the current sample index that it is playing from.
   This offset can be set manually, though it is normally set to 0.
        
   <p>Sinc can be copy-cloned: the copies share the same sound array.
**/

public class Sinc extends Osc 
    {
    public static final int NO_LOOPING = -1;
    public static final int DEFAULT_WINDOW_SIZE = 8;
        
    double[] wav;								// the original pcm samples
    double wavHz = 440;
    int windowSize = DEFAULT_WINDOW_SIZE;
    long startTick = 0;
    Unit gate;
    boolean init = false;
    boolean started = false;
    boolean free = false;
    int loopPoint = NO_LOOPING;
    int offset = 0;
    
    protected Sinc()
        {
        }
    
    /** Copy a Sinc wave */
    public Sinc(Sinc other)
        {
        wav = other.wav;
        wavHz = other.wavHz;
        windowSize = other.windowSize;
        startTick = other.startTick;
        gate = other.gate;
        init = other.init;
        started = other.started;
        free = other.free;
        loopPoint = other.loopPoint;
        offset = other.offset;
        setFrequencyUnit(other.getFrequencyUnit());
        }
        
    public Sinc(double[] wav, int loopPoint, boolean free)
        {
        this.loopPoint = loopPoint;
        this.free = free;
        this.wav = wav;
        }

    public Sinc(String resourceName, Class relativetoClass, int loopPoint, boolean free)
        {
        this.loopPoint = loopPoint;
        this.free = free;
        this.wav = loadResource(resourceName, relativetoClass);
        }

    public Sinc(String resourceName, Class relativetoClass, boolean free)
        {
        this(resourceName, relativetoClass, 0, free);
        }

    public Sinc(String resourceName, Class relativetoClass)
        {
        this(resourceName, relativetoClass, false);
        }

    public Sinc(File file, int loopPoint, boolean free)
        {
        this.loopPoint = loopPoint;
        this.free = free;
        this.wav = loadFile(file);
        }

    public Sinc(String filename, int loopPoint, boolean free)
        {
        this(new File(filename), loopPoint, free);
        }

    public Sinc(String filename, boolean free)
        {
        this(filename, 0, free);
        }

    public Sinc(String filename)
        {
        this(filename, false);
        }

    public int getWindowSize()
        {
        return windowSize;
        }
                
    public void setWindowSize(int size)
        {
        size = (size / 2) * 2;
        if (size <= 0) size = DEFAULT_WINDOW_SIZE;
        windowSize = size;
        }
                
    public int getLength()
        {
        return wav.length;
        }
        
    public int getLoopPoint()
        {
        return loopPoint;
        } 

    public void setLoopPoint(int l)
        {
        loopPoint = l;
        }
                
    public boolean isFree()
        {
        return free;
        }

    public void setFree(boolean val)
        {
        free = val;
        }

    public double getGate() 
        {
        return gate.getValue();
        }

    public void setGate(Unit gate) 
        {
        this.gate = gate;
        }
    
    public void setBasePitch(double hz)
        {
        wavHz = hz;
        }
        
    public double getBasePitch()
        {
        return wavHz;
        }
    
    public int getOffset() 
        { 
        return offset; 
        }
    
    public void setOffset(int val) 
        { 
        offset = val; 
        }

    // This is used by wavetable to make sure that all the sincs are, well, in sync even
    // though they don't all have tick() called at a consistent time relative to one another.
    // This is accomplished by giving them the same baseline start tick, namely 0.
    public void setStartTick(int tick) 
        { 
        startTick = tick; 
        init = true; 
        }
    


                

    /** Extraction Function: returns the value of sample # k (+ offset) in the sound.
        This is more than just an array lookup because k may be
        beyond the sample length and so we must compute the
        loop wrap-around position. */
    public double e(int k)
        {
        k += offset;
        if (k < 0) k += wav.length;
        if (k >= wav.length)
            {
            if (loopPoint < 0) return 0.5;          // zero sound
            else
                {
                int loopLength = wav.length - loopPoint;
                k -= wav.length;
                if (k >= loopLength)
                    {
                    k -= loopLength;
                    }
                if (k >= loopLength)
                    {
                    k = k % loopLength; 
                    }
                k = k + loopPoint;
                }
            }
        return wav[k];
        }
        
    public double sinc(double x)
        {
        //// IMPLEMENT ME
		
		/// Intead of Sin, you can use Utils.fastIntSin, which is much faster but less accurate
            if (x == 0) {
                return 1;
            }

            return Utils.fastIntSin(x) / x;
        }
                
    public double window(double m, double M)
        {
        //// IMPLEMENT ME
		
	    // blackman window
		/// Intead of Cos, you can use Utils.fastIntCos, which is much faster but less accurate

            double coef = 2 * Math.PI / M;

            double cos1 = Utils.fastIntCos(coef * m);
            double cos2 = Utils.fastIntCos(coef * 2 * m);

            // I got these terms from this cite on science direct: https://www.sciencedirect.com/topics/engineering/blackman-window
            double term1 = 793.0 / 18608.0;
            double term2 = 9240.0 / 18608.0;
            double term3 = 1403.0 / 18608.0;

            return term1 - term2 * cos1 + term3 * cos2;
        }
        
    public double tick(long tickCount) 
        {
        if (isFree())
            {
            if (!init)
                {
                startTick = tickCount;
                init = true;
                }
            }
        else
            {
            double gate = getGate();
            if (gate == 1 && !started)  // we're now starting
                {
                init = true;
                started = true;
                startTick = tickCount;
                }
            else if (gate == 0)
                {
                started = false; 
                }
            }
            
        if (!init)
        	{
            return 0.5;  // haven't started yet
            }
            
		// I compute these for you.
        double ra = Config.SAMPLING_RATE * valueToHz(getFrequencyUnit().getValue() / wavHz);                                                                             // R_a
        double rb = Config.SAMPLING_RATE;
        int M = windowSize * 2;                             // window range
        double j = (double)(tickCount - startTick);         // sample position
        // extraction function is e(k)
        // window is window(m, M)

		
		//// IMPLEMENT ME
		
		/// The is the core of Windowed Sinc Interpolation
		/// Compute J, kLo, and jHi.  You might also define f to be min(1, rb/ra)
		/// Then compute and return bj


            double J = j * ra / rb;

            int klo = (int)(J - M / 2);
            int khi = (int)(J + M / 2);

            double f = Math.min(1, rb/ra);

            double sum = 0.0;
            for(int k = klo; k < khi; k++) {
                sum += sinc(f * (k - J)) * window(k - J + M / 2, M) * e(k);
            }

            return sum;
        }

    public double[] loadResource(String resourceFilename, Class cls)
        { 
        try
            {
            WavFile wavFile = WavFile.openWavResource(cls, resourceFilename);
            return load(wavFile);
            }
        catch (WavFileException ex)
            {
            ex.printStackTrace();
            }
        catch (IOException ex)
            {
            ex.printStackTrace();
            }
        return new double[256];         // empty
        }
                
    public double[] loadFile(File file)
        { 
        try
            {
            WavFile wavFile = WavFile.openWavFile(file);
            return load(wavFile);
            }
        catch (WavFileException ex)
            {
            ex.printStackTrace();
            }
        catch (IOException ex)
            {
            ex.printStackTrace();
            }
        return new double[256];         // empty
        }
                
    public double[] load(WavFile wavFile) throws IOException, WavFileException
        { 
        wavFile.display();
        int numChannels = wavFile.getNumChannels();
        if (numChannels != 1)
            {
            System.err.println("WAV files must have only one channel.");
            return new double[256];         // empty
            }
        else
            {
            ArrayList buf = new ArrayList();
            int[] tbuf = new int[1024];
            while(true)
                {
                int read = wavFile.readFrames(tbuf, tbuf.length);
                if (read <= 0) break;
                for(int i = 0; i < read; i++)
                    {
                    buf.add(Double.valueOf((tbuf[i] + 32768) / 65536.0));
                    }
                }
            double[] wav = new double[buf.size()];
                                                        
            for(int i = 0; i < buf.size(); i++)
                {
                wav[i] = ((Double)(buf.get(i))).doubleValue();
                }
            return wav;
            }
        }
    }
