package mc959.flamingo;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.joml.Matrix4f;

final class FlamingoRingGeometry {
    private static final Identifier WHITE = Identifier.of("minecraft", "textures/block/white_concrete.png");
    private static final int PINK_R = 231, PINK_G = 2, PINK_B = 114;
    private static final Mesh ORIGINAL_MODEL = loadModel();

    static void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
        VertexConsumer out = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        if (ORIGINAL_MODEL != null) {
            renderOriginal(ORIGINAL_MODEL, out, matrices.peek(), light, overlay);
            // Add two tiny raised black eyes as separate geometry, not broad dark patches.
            MatrixStack.Entry eyeEntry = matrices.peek();
            Matrix4f eyeMatrix = eyeEntry.getPositionMatrix();
            ellipsoid(out, eyeMatrix, eyeEntry, 0.255f, 0.600f, 0.438f,
                    0.009f, 0.010f, 0.007f, 0, 0, 0, light, overlay);
            ellipsoid(out, eyeMatrix, eyeEntry, 0.255f, 0.600f, 0.562f,
                    0.009f, 0.010f, 0.007f, 0, 0, 0, light, overlay);
            return;
        }
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f pos = entry.getPositionMatrix();
        torus(out,pos,entry,0.5f,0.20f,0.5f,0.305f,0.092f,48,16,PINK_R,PINK_G,PINK_B,light,overlay);
        tube(out,pos,entry,new float[][]{{0.70f,0.25f,0.50f},{0.78f,0.36f,0.50f},{0.80f,0.49f,0.50f},{0.75f,0.60f,0.50f},{0.68f,0.64f,0.50f}},
                new float[]{0.082f,0.074f,0.063f,0.057f,0.055f},12,PINK_R,PINK_G,PINK_B,light,overlay);
        ellipsoid(out,pos,entry,0.665f,0.665f,0.50f,0.105f,0.082f,0.075f,PINK_R,PINK_G,PINK_B,light,overlay);
        tube(out,pos,entry,new float[][]{{0.62f,0.665f,0.50f},{0.535f,0.642f,0.50f}},new float[]{0.043f,0.006f},10,28,18,12,light,overlay);
        ellipsoid(out,pos,entry,0.688f,0.690f,0.423f,0.014f,0.014f,0.010f,0,0,0,light,overlay);
        ellipsoid(out,pos,entry,0.688f,0.690f,0.577f,0.014f,0.014f,0.010f,0,0,0,light,overlay);
        ellipsoid(out,pos,entry,0.50f,0.285f,0.245f,0.16f,0.055f,0.075f,PINK_R,PINK_G,PINK_B,light,overlay);
        ellipsoid(out,pos,entry,0.50f,0.285f,0.755f,0.16f,0.055f,0.075f,PINK_R,PINK_G,PINK_B,light,overlay);
    }

    private static void renderOriginal(Mesh mesh, VertexConsumer out, MatrixStack.Entry entry, int light, int overlay) {
        Matrix4f matrix = entry.getPositionMatrix();
        float scale = 0.88f / Math.max(mesh.maxX-mesh.minX, mesh.maxZ-mesh.minZ);
        float centerX=(mesh.minX+mesh.maxX)*0.5f, centerZ=(mesh.minZ+mesh.maxZ)*0.5f;
        for (int i=0;i<mesh.indices.length;i+=3) {
            modelVertex(mesh,mesh.indices[i],out,matrix,entry,centerX,centerZ,scale,light,overlay);
            modelVertex(mesh,mesh.indices[i+1],out,matrix,entry,centerX,centerZ,scale,light,overlay);
            modelVertex(mesh,mesh.indices[i+2],out,matrix,entry,centerX,centerZ,scale,light,overlay);
            // The entity cutout render layer consumes quads; repeat the last vertex to form a triangle.
            modelVertex(mesh,mesh.indices[i+2],out,matrix,entry,centerX,centerZ,scale,light,overlay);
        }
    }

    private static void modelVertex(Mesh mesh,int index,VertexConsumer out,Matrix4f matrix,MatrixStack.Entry entry,
            float centerX,float centerZ,float scale,int light,int overlay) {
        int p=index*3;
        float x=0.5f+(mesh.positions[p]-centerX)*scale;
        float y=0.045f+(mesh.positions[p+1]-mesh.minY)*scale;
        float z=0.5f+(mesh.positions[p+2]-centerZ)*scale;
        int r=PINK_R,g=PINK_G,b=PINK_B;
        // Preserve the original hot-pink body and head; tint the whole beak yellow.
        // Eyes are rendered as two small, separate black ellipsoids above.
        boolean beak = x<0.205f && y>0.325f && y<0.555f
                && Math.abs(z-0.5f)<0.082f;
        if (beak) { r=255; g=205; b=18; }
        vertex(out,matrix,entry,x,y,z,mesh.normals[p],mesh.normals[p+1],mesh.normals[p+2],r,g,b,light,overlay);
    }

    private static Mesh loadModel() {
        try (InputStream stream=FlamingoRingGeometry.class.getResourceAsStream("/assets/flamingoswimring/models/flamingo_mesh.glb")) {
            if(stream==null) return null;
            byte[] bytes=stream.readAllBytes();
            ByteBuffer file=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            if(file.getInt(0)!=0x46546C67) return null;
            int jsonLength=file.getInt(12), binHeader=20+jsonLength, binStart=binHeader+8;
            String json=new String(bytes,20,jsonLength,java.nio.charset.StandardCharsets.UTF_8).trim();
            JsonObject root=JsonParser.parseString(json).getAsJsonObject();
            JsonObject primitive=root.getAsJsonArray("meshes").get(0).getAsJsonObject().getAsJsonArray("primitives").get(0).getAsJsonObject();
            JsonObject attributes=primitive.getAsJsonObject("attributes");
            int posIndex=attributes.get("POSITION").getAsInt();
            int normalIndex=attributes.has("NORMAL")?attributes.get("NORMAL").getAsInt():-1;
            int idxIndex=primitive.get("indices").getAsInt();
            JsonArray accessors=root.getAsJsonArray("accessors"), views=root.getAsJsonArray("bufferViews");
            JsonObject pa=accessors.get(posIndex).getAsJsonObject(), ia=accessors.get(idxIndex).getAsJsonObject();
            JsonObject pv=views.get(pa.get("bufferView").getAsInt()).getAsJsonObject();
            JsonObject iv=views.get(ia.get("bufferView").getAsInt()).getAsJsonObject();
            int vertexCount=pa.get("count").getAsInt(), indexCount=ia.get("count").getAsInt();
            int positionOffset=binStart+pv.get("byteOffset").getAsInt()+(pa.has("byteOffset")?pa.get("byteOffset").getAsInt():0);
            int positionStride=pv.has("byteStride")?pv.get("byteStride").getAsInt():12;
            int indexOffset=binStart+iv.get("byteOffset").getAsInt()+(ia.has("byteOffset")?ia.get("byteOffset").getAsInt():0);
            int indexType=ia.get("componentType").getAsInt(), indexStride=indexType==5121?1:indexType==5123?2:4;
            ByteBuffer data=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            float[] positions=new float[vertexCount*3];
            float minX=Float.MAX_VALUE,minY=Float.MAX_VALUE,minZ=Float.MAX_VALUE,maxX=-Float.MAX_VALUE,maxY=-Float.MAX_VALUE,maxZ=-Float.MAX_VALUE;
            for(int i=0;i<vertexCount;i++){
                int at=positionOffset+i*positionStride;
                float x=data.getFloat(at),y=data.getFloat(at+4),z=data.getFloat(at+8);
                positions[i*3]=x;positions[i*3+1]=y;positions[i*3+2]=z;
                minX=Math.min(minX,x);minY=Math.min(minY,y);minZ=Math.min(minZ,z);
                maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);maxZ=Math.max(maxZ,z);
            }
            float[] normals=new float[positions.length];
            int[] indices=new int[indexCount];
            for(int i=0;i<indexCount;i++){
                int at=indexOffset+i*indexStride;
                indices[i]=indexType==5121?(data.get(at)&255):indexType==5123?(data.getShort(at)&65535):data.getInt(at);
            }

            // The source GLB has flat face normals and split vertices. Average
            // normals at coincident positions to restore smooth inflatable surfaces.
            Map<VertexKey,float[]> sums=new HashMap<>();
            int normalOffset=0,normalStride=12;
            if(normalIndex>=0){
                JsonObject na=accessors.get(normalIndex).getAsJsonObject();
                JsonObject nv=views.get(na.get("bufferView").getAsInt()).getAsJsonObject();
                normalOffset=binStart+nv.get("byteOffset").getAsInt()+(na.has("byteOffset")?na.get("byteOffset").getAsInt():0);
                normalStride=nv.has("byteStride")?nv.get("byteStride").getAsInt():12;
            }
            for(int i=0;i<vertexCount;i++){
                int p=i*3;
                VertexKey key=new VertexKey(Math.round(positions[p]*10000.0f),
                        Math.round(positions[p+1]*10000.0f),Math.round(positions[p+2]*10000.0f));
                float[] sum=sums.computeIfAbsent(key,k->new float[3]);
                if(normalIndex>=0){
                    int at=normalOffset+i*normalStride;
                    sum[0]+=data.getFloat(at);sum[1]+=data.getFloat(at+4);sum[2]+=data.getFloat(at+8);
                }
            }
            if(normalIndex<0){
                for(int i=0;i<indices.length;i+=3){
                    int a=indices[i],b=indices[i+1],c=indices[i+2];
                    int ap=a*3,bp=b*3,cp=c*3;
                    float abx=positions[bp]-positions[ap],aby=positions[bp+1]-positions[ap+1],abz=positions[bp+2]-positions[ap+2];
                    float acx=positions[cp]-positions[ap],acy=positions[cp+1]-positions[ap+1],acz=positions[cp+2]-positions[ap+2];
                    float nx=aby*acz-abz*acy,ny=abz*acx-abx*acz,nz=abx*acy-aby*acx;
                    for(int v:new int[]{a,b,c}){
                        int vp=v*3;
                        VertexKey key=new VertexKey(Math.round(positions[vp]*10000.0f),
                                Math.round(positions[vp+1]*10000.0f),Math.round(positions[vp+2]*10000.0f));
                        float[] sum=sums.computeIfAbsent(key,k->new float[3]);
                        sum[0]+=nx;sum[1]+=ny;sum[2]+=nz;
                    }
                }
            }
            for(int i=0;i<vertexCount;i++){
                int p=i*3;
                VertexKey key=new VertexKey(Math.round(positions[p]*10000.0f),
                        Math.round(positions[p+1]*10000.0f),Math.round(positions[p+2]*10000.0f));
                float[] sum=sums.get(key);
                float len=(float)Math.sqrt(sum[0]*sum[0]+sum[1]*sum[1]+sum[2]*sum[2]);
                if(len>1.0e-8f){normals[p]=sum[0]/len;normals[p+1]=sum[1]/len;normals[p+2]=sum[2]/len;}
            }
            return new Mesh(positions,normals,indices,minX,minY,minZ,maxX,maxY,maxZ);
        } catch(Exception ignored){ return null; }
    }

    private record VertexKey(int x,int y,int z) {}

    private static final class Mesh {
        final float[] positions,normals; final int[] indices;
        final float minX,minY,minZ,maxX,maxY,maxZ;
        Mesh(float[] p,float[] n,int[] i,float a,float b,float c,float d,float e,float f){
            positions=p;normals=n;indices=i;minX=a;minY=b;minZ=c;maxX=d;maxY=e;maxZ=f;
        }
    }

    private static void torus(VertexConsumer o,Matrix4f p,MatrixStack.Entry n,float cx,float cy,float cz,float major,float minor,int around,int sides,int r,int g,int b,int light,int overlay){
        for(int i=0;i<around;i++){float u0=(float)(Math.PI*2*i/around),u1=(float)(Math.PI*2*(i+1)/around);
            for(int j=0;j<sides;j++){float v0=(float)(Math.PI*2*j/sides),v1=(float)(Math.PI*2*(j+1)/sides);
                torusVertex(o,p,n,cx,cy,cz,major,minor,u0,v0,r,g,b,light,overlay);torusVertex(o,p,n,cx,cy,cz,major,minor,u1,v0,r,g,b,light,overlay);
                torusVertex(o,p,n,cx,cy,cz,major,minor,u1,v1,r,g,b,light,overlay);torusVertex(o,p,n,cx,cy,cz,major,minor,u0,v1,r,g,b,light,overlay);
            }
        }
    }
    private static void torusVertex(VertexConsumer o,Matrix4f p,MatrixStack.Entry n,float cx,float cy,float cz,float major,float minor,float u,float v,int r,int g,int b,int light,int overlay){
        float cv=(float)Math.cos(v),sv=(float)Math.sin(v),cu=(float)Math.cos(u),su=(float)Math.sin(u);
        vertex(o,p,n,cx+(major+minor*cv)*cu,cy+minor*sv,cz+(major+minor*cv)*su,cv*cu,sv,cv*su,r,g,b,light,overlay);
    }
    private static void tube(VertexConsumer o,Matrix4f p,MatrixStack.Entry n,float[][] points,float[] radii,int sides,int r,int g,int b,int light,int overlay){
        for(int s=0;s<points.length-1;s++){float[] a=points[s],c=points[s+1];float dx=c[0]-a[0],dy=c[1]-a[1],dz=c[2]-a[2],len=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);dx/=len;dy/=len;dz/=len;
            float rx=(dy*dy+dz*dz<0.001f)?1:0,ry=(dy*dy+dz*dz<0.001f)?0:1,rz=0,sx=dy*rz-dz*ry,sy=dz*rx-dx*rz,sz=dx*ry-dy*rx,sl=(float)Math.sqrt(sx*sx+sy*sy+sz*sz);sx/=sl;sy/=sl;sz/=sl;
            float ux=dy*sz-dz*sy,uy=dz*sx-dx*sz,uz=dx*sy-dy*sx;
            for(int j=0;j<sides;j++){float t0=(float)(Math.PI*2*j/sides),t1=(float)(Math.PI*2*(j+1)/sides);
                tubeVertex(o,p,n,a,radii[s],sx,sy,sz,ux,uy,uz,t0,r,g,b,light,overlay);tubeVertex(o,p,n,c,radii[s+1],sx,sy,sz,ux,uy,uz,t0,r,g,b,light,overlay);
                tubeVertex(o,p,n,c,radii[s+1],sx,sy,sz,ux,uy,uz,t1,r,g,b,light,overlay);tubeVertex(o,p,n,a,radii[s],sx,sy,sz,ux,uy,uz,t1,r,g,b,light,overlay);
            }
        }
    }
    private static void tubeVertex(VertexConsumer o,Matrix4f p,MatrixStack.Entry n,float[] c,float radius,float sx,float sy,float sz,float ux,float uy,float uz,float angle,int r,int g,int b,int light,int overlay){
        float ca=(float)Math.cos(angle),sa=(float)Math.sin(angle),nx=sx*ca+ux*sa,ny=sy*ca+uy*sa,nz=sz*ca+uz*sa;
        vertex(o,p,n,c[0]+radius*nx,c[1]+radius*ny,c[2]+radius*nz,nx,ny,nz,r,g,b,light,overlay);
    }
    private static void ellipsoid(VertexConsumer o,Matrix4f p,MatrixStack.Entry n,float cx,float cy,float cz,float rx,float ry,float rz,int r,int g,int bl,int light,int overlay){
        int rings=12,sides=20;for(int i=0;i<rings;i++){float a0=(float)(-Math.PI/2+Math.PI*i/rings),a1=(float)(-Math.PI/2+Math.PI*(i+1)/rings);
            for(int j=0;j<sides;j++){float b0=(float)(Math.PI*2*j/sides),b1=(float)(Math.PI*2*(j+1)/sides);
                sphereVertex(o,p,n,cx,cy,cz,rx,ry,rz,a0,b0,r,g,bl,light,overlay);sphereVertex(o,p,n,cx,cy,cz,rx,ry,rz,a1,b0,r,g,bl,light,overlay);
                sphereVertex(o,p,n,cx,cy,cz,rx,ry,rz,a1,b1,r,g,bl,light,overlay);sphereVertex(o,p,n,cx,cy,cz,rx,ry,rz,a0,b1,r,g,bl,light,overlay);
            }
        }
    }
    private static void sphereVertex(VertexConsumer o,Matrix4f p,MatrixStack.Entry n,float cx,float cy,float cz,float rx,float ry,float rz,float a,float b,int r,int g,int bl,int light,int overlay){
        float x=(float)Math.cos(a)*(float)Math.cos(b),y=(float)Math.sin(a),z=(float)Math.cos(a)*(float)Math.sin(b),nx=x/rx,ny=y/ry,nz=z/rz,len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        vertex(o,p,n,cx+rx*x,cy+ry*y,cz+rz*z,nx/len,ny/len,nz/len,r,g,bl,light,overlay);
    }
    private static void vertex(VertexConsumer o,Matrix4f p,MatrixStack.Entry n,float x,float y,float z,float nx,float ny,float nz,int r,int g,int b,int light,int overlay){
        o.vertex(p,x,y,z).color(r,g,b,255).texture(0.5f,0.5f).overlay(overlay).light(light).normal(n,nx,ny,nz);
    }
}