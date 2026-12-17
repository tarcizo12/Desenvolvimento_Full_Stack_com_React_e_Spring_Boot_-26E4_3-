import { Navigate, useLocation } from 'react-router-dom'
import type { ReactNode } from 'react'
import { useAppSelector } from '../store/hooks'

const ProtectedRoute = ({
  children,
  allowedRoles,
}: {
  children: ReactNode
  allowedRoles?: string[]
}) => {
  const authenticated = useAppSelector((state) => state.auth.accessToken.length > 0)
  const role = useAppSelector((state) => state.auth.role)
  const location = useLocation()

  if (!authenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  if (allowedRoles && !allowedRoles.includes(role)) {
    return <Navigate to="/produtos" replace />
  }

  return <>{children}</>
}

export default ProtectedRoute
