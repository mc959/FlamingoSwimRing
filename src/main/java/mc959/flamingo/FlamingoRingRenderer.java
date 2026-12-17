package mc959.flamingo;

import net.minecraft.client.render.*;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public class FlamingoRingRenderer implements BlockEntityRenderer<FlamingoRingBlockEntity> {
    public FlamingoRingRenderer(BlockEntityRendererFactory.Context context) {}

    @Override
    public void render(FlamingoRingBlockEntity entity, float tickDelta, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, int overlay) {
        matrices.push();
        if (entity.getCachedState().get(FlamingoRingBlock.WATERLOGGED)) {
            matrices.translate(0.0, 0.85, 0.0);
        }
        FlamingoRingGeometry.render(matrices, vertexConsumers, light, overlay);
        matrices.pop();
    }
}

final class FlamingoRingGeometry {
    private static final Identifier WHITE = Identifier.of("minecraft", "textures/block/white_concrete.png");
    private static final int PINK_R = 231, PINK_G = 2, PINK_B = 114;

    static void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
        VertexConsumer pink = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f pos = entry.getPositionMatrix();
        MatrixStack.Entry normal = entry;

        torus(pink, pos, normal, 0.5f, 0.20f, 0.5f, 0.305f, 0.092f,
                48, 16, PINK_R, PINK_G, PINK_B, light, overlay);
        tube(pink, pos, normal, new float[][]{
                {0.70f, 0.25f, 0.50f}, {0.78f, 0.36f, 0.50f},
                {0.80f, 0.49f, 0.50f}, {0.75f, 0.60f, 0.50f},
                {0.68f, 0.64f, 0.50f}
        }, new float[]{0.082f, 0.074f, 0.063f, 0.057f, 0.055f},
                12, PINK_R, PINK_G, PINK_B, light, overlay);
        ellipsoid(pink, pos, normal, 0.665f, 0.665f, 0.50f, 0.105f, 0.082f, 0.075f,
                PINK_R, PINK_G, PINK_B, light, overlay);
        tube(pink, pos, normal, new float[][]{{0.62f,0.665f,0.50f},{0.535f,0.642f,0.50f}},
                new float[]{0.043f,0.006f}, 10, 28, 18, 12, light, overlay);
        ellipsoid(pink, pos, normal, 0.688f, 0.690f, 0.423f, 0.014f, 0.014f, 0.010f,
                20, 16, 12, light, overlay);
        ellipsoid(pink, pos, normal, 0.688f, 0.690f, 0.577f, 0.014f, 0.014f, 0.010f,
                20, 16, 12, light, overlay);
        ellipsoid(pink, pos, normal, 0.50f, 0.285f, 0.245f, 0.16f, 0.055f, 0.075f,
                PINK_R, PINK_G, PINK_B, light, overlay);
        ellipsoid(pink, pos, normal, 0.50f, 0.285f, 0.755f, 0.16f, 0.055f, 0.075f,
                PINK_R, PINK_G, PINK_B, light, overlay);
    }

    private static void torus(VertexConsumer out, Matrix4f p, MatrixStack.Entry n, float cx, float cy, float cz,
            float major, float minor, int around, int sides, int r, int g, int b, int light, int overlay) {
        for (int i=0;i<around;i++) {
            float u0=(float)(Math.PI*2*i/around), u1=(float)(Math.PI*2*(i+1)/around);
            for (int j=0;j<sides;j++) {
                float v0=(float)(Math.PI*2*j/sides), v1=(float)(Math.PI*2*(j+1)/sides);
                torusVertex(out,p,n,cx,cy,cz,major,minor,u0,v0,r,g,b,light,overlay);
                torusVertex(out,p,n,cx,cy,cz,major,minor,u1,v0,r,g,b,light,overlay);
                torusVertex(out,p,n,cx,cy,cz,major,minor,u1,v1,r,g,b,light,overlay);
                torusVertex(out,p,n,cx,cy,cz,major,minor,u0,v1,r,g,b,light,overlay);
            }
        }
    }

    private static void torusVertex(VertexConsumer out, Matrix4f p, MatrixStack.Entry n, float cx,float cy,float cz,
            float major,float minor,float u,float v,int r,int g,int b,int light,int overlay) {
        float cv=(float)Math.cos(v), sv=(float)Math.sin(v), cu=(float)Math.cos(u), su=(float)Math.sin(u);
        float x=cx+(major+minor*cv)*cu, y=cy+minor*sv, z=cz+(major+minor*cv)*su;
        vertex(out,p,n,x,y,z,cv*cu,sv,cv*su,r,g,b,light,overlay);
    }

    private static void tube(VertexConsumer out, Matrix4f p, MatrixStack.Entry n, float[][] points, float[] radii,
            int sides, int r, int g, int b, int light, int overlay) {
        for (int s=0;s<points.length-1;s++) {
            float[] a=points[s], c=points[s+1];
            float dx=c[0]-a[0],dy=c[1]-a[1],dz=c[2]-a[2];
            float len=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);dx/=len;dy/=len;dz/=len;
            float rx=(dy*dy+dz*dz<0.001f)?1:0, ry=(dy*dy+dz*dz<0.001f)?0:1, rz=0;
            float sx=dy*rz-dz*ry,sy=dz*rx-dx*rz,sz=dx*ry-dy*rx;
            float sl=(float)Math.sqrt(sx*sx+sy*sy+sz*sz);sx/=sl;sy/=sl;sz/=sl;
            float ux=dy*sz-dz*sy,uy=dz*sx-dx*sz,uz=dx*sy-dy*sx;
            for(int j=0;j<sides;j++) {
                float t0=(float)(Math.PI*2*j/sides),t1=(float)(Math.PI*2*(j+1)/sides);
                tubeVertex(out,p,n,a,radii[s],sx,sy,sz,ux,uy,uz,t0,r,g,b,light,overlay);
                tubeVertex(out,p,n,c,radii[s+1],sx,sy,sz,ux,uy,uz,t0,r,g,b,light,overlay);
                tubeVertex(out,p,n,c,radii[s+1],sx,sy,sz,ux,uy,uz,t1,r,g,b,light,overlay);
                tubeVertex(out,p,n,a,radii[s],sx,sy,sz,ux,uy,uz,t1,r,g,b,light,overlay);
            }
        }
    }

    private static void tubeVertex(VertexConsumer out,Matrix4f p,MatrixStack.Entry n,float[] c,float radius,
            float sx,float sy,float sz,float ux,float uy,float uz,float angle,int r,int g,int b,int light,int overlay) {
        float ca=(float)Math.cos(angle),sa=(float)Math.sin(angle);
        float nx=sx*ca+ux*sa,ny=sy*ca+uy*sa,nz=sz*ca+uz*sa;
        vertex(out,p,n,c[0]+radius*nx,c[1]+radius*ny,c[2]+radius*nz,nx,ny,nz,r,g,b,light,overlay);
    }

    private static void ellipsoid(VertexConsumer out, Matrix4f p, MatrixStack.Entry n, float cx,float cy,float cz,
            float rx,float ry,float rz,int r,int g,int bl,int light,int overlay) {
        int rings=12,sides=20;
        for(int i=0;i<rings;i++) {
            float a0=(float)(-Math.PI/2+Math.PI*i/rings),a1=(float)(-Math.PI/2+Math.PI*(i+1)/rings);
            for(int j=0;j<sides;j++) {
                float b0=(float)(Math.PI*2*j/sides),b1=(float)(Math.PI*2*(j+1)/sides);
                sphereVertex(out,p,n,cx,cy,cz,rx,ry,rz,a0,b0,r,g,bl,light,overlay);
                sphereVertex(out,p,n,cx,cy,cz,rx,ry,rz,a1,b0,r,g,bl,light,overlay);
                sphereVertex(out,p,n,cx,cy,cz,rx,ry,rz,a1,b1,r,g,bl,light,overlay);
                sphereVertex(out,p,n,cx,cy,cz,rx,ry,rz,a0,b1,r,g,bl,light,overlay);
            }
        }
    }

    private static void sphereVertex(VertexConsumer out,Matrix4f p,MatrixStack.Entry n,float cx,float cy,float cz,
            float rx,float ry,float rz,float a,float b,int r,int g,int bl,int light,int overlay) {
        float x=(float)Math.cos(a)*(float)Math.cos(b),y=(float)Math.sin(a),z=(float)Math.cos(a)*(float)Math.sin(b);
        float nx=x/rx,ny=y/ry,nz=z/rz,nl=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        vertex(out,p,n,cx+rx*x,cy+ry*y,cz+rz*z,nx/nl,ny/nl,nz/nl,r,g,bl,light,overlay);
    }

    private static void vertex(VertexConsumer out,Matrix4f p,MatrixStack.Entry n,float x,float y,float z,
            float nx,float ny,float nz,int r,int g,int b,int light,int overlay) {
        out.vertex(p,x,y,z).color(r,g,b,255).texture(0,0).overlay(overlay).light(light).normal(n,nx,ny,nz);
    }
}
